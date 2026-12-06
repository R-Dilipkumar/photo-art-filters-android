package com.artisan.nprstudio.lab

import java.util.EnumMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class Recipe(
    val values: Map<Adjust, Float> = emptyMap(),
    val curves: List<CurveSet> = emptyList(),
    val options: Options = Options()
) {
    operator fun get(adjust: Adjust): Float = values[adjust] ?: 0f

    fun with(adjust: Adjust, value: Float): Recipe {
        val clamped = adjust.clamp(value)
        return copy(values = if (clamped == 0f) values - adjust else values + (adjust to clamped))
    }

    fun withCurves(set: CurveSet): Recipe =
        copy(curves = if (set.isIdentity) emptyList() else listOf(set))

    val editableCurves: CurveSet get() = curves.lastOrNull() ?: CurveSet()

    val isNeutral: Boolean
        get() = values.values.all { it == 0f } && curves.all { it.isIdentity } && options == Options()

    operator fun plus(above: Recipe): Recipe = Stacking.combine(listOf(this to 1f, above to 1f))

    companion object {
        val NEUTRAL = Recipe()
    }
}

object Stacking {

    fun combine(layers: List<Pair<Recipe, Float>>, clampToRange: Boolean = true): Recipe {
        val sums = EnumMap<Adjust, Float>(Adjust::class.java)
        val vectorX = EnumMap<Adjust, Float>(Adjust::class.java)
        val vectorY = EnumMap<Adjust, Float>(Adjust::class.java)
        val curves = mutableListOf<CurveSet>()
        var options = Options()
        for ((recipe, strength) in layers) {
            if (strength <= 0f) continue
            for ((adjust, value) in recipe.values) {
                if (adjust.isAngle) continue
                val angleParam = Adjust.ANGLE_FOR_AMOUNT[adjust]
                if (angleParam != null) {
                    val radians = Math.toRadians(recipe[angleParam].toDouble())
                    val amount = value * strength
                    vectorX[adjust] = (vectorX[adjust] ?: 0f) + amount * cos(radians).toFloat()
                    vectorY[adjust] = (vectorY[adjust] ?: 0f) + amount * sin(radians).toFloat()
                } else {
                    sums[adjust] = (sums[adjust] ?: 0f) + value * strength
                }
            }
            for (set in recipe.curves) if (!set.isIdentity) curves += if (strength >= 1f) set else set.scaled(strength)
            options = recipe.options.over(options)
        }
        for ((amountParam, angleParam) in Adjust.ANGLE_FOR_AMOUNT) {
            val x = vectorX[amountParam] ?: continue
            val y = vectorY[amountParam] ?: 0f
            val amount = hypot(x, y)
            if (amount < 1e-3f) continue
            sums[amountParam] = amount
            var degrees = Math.toDegrees(atan2(y, x).toDouble()).toFloat()
            if (degrees < 0f) degrees += 360f
            sums[angleParam] = degrees
        }
        val values = sums.filterValues { it != 0f }
            .mapValues { (adjust, value) -> if (clampToRange) adjust.clamp(value) else value }
        return Recipe(values, curves, options)
    }
}

fun CurveSet.scaled(strength: Float): CurveSet {
    fun Curve.toward(): Curve =
        if (isIdentity) this else Curve.of(points.map { CurvePoint(it.x, it.x + (it.y - it.x) * strength) })
    return CurveSet(master.toward(), red.toward(), green.toward(), blue.toward())
}

class RecipeBuilder(base: Recipe = Recipe.NEUTRAL) {
    private val values = EnumMap<Adjust, Float>(Adjust::class.java).apply { putAll(base.values) }
    private val curves = base.curves.toMutableList()
    private var options = base.options
    private var pendingCurves = CurveSet()

    operator fun Adjust.invoke(value: Number) {
        values[this] = value.toFloat()
    }

    fun add(adjust: Adjust, delta: Number) {
        values[adjust] = (values[adjust] ?: 0f) + delta.toFloat()
    }

    fun get(adjust: Adjust): Float = values[adjust] ?: 0f

    fun rgbCurve(spec: String) {
        pendingCurves = pendingCurves.copy(master = Curve.parse(spec))
    }

    fun redCurve(spec: String) {
        pendingCurves = pendingCurves.copy(red = Curve.parse(spec))
    }

    fun greenCurve(spec: String) {
        pendingCurves = pendingCurves.copy(green = Curve.parse(spec))
    }

    fun blueCurve(spec: String) {
        pendingCurves = pendingCurves.copy(blue = Curve.parse(spec))
    }

    fun frame(frame: FrameStyle) {
        options = options.copy(frame = frame)
    }

    fun paper(paper: Paper) {
        options = options.copy(paper = paper)
    }

    fun stamp(stamp: Stamp) {
        options = options.copy(stamp = stamp)
    }

    fun bwFilter(filter: BwFilter) {
        options = options.copy(bwFilter = filter)
    }

    fun leakColor(color: LeakColor) {
        options = options.copy(leakColor = color)
    }

    fun crop(ratio: CropRatio) {
        options = options.copy(crop = ratio)
    }

    fun build(): Recipe {
        val allCurves = if (pendingCurves.isIdentity) curves else curves + pendingCurves
        val kept = values.filterValues { it != 0f }.mapValues { (adjust, value) -> adjust.clamp(value) }
        return Recipe(kept, allCurves, options)
    }
}

fun recipe(base: Recipe = Recipe.NEUTRAL, block: RecipeBuilder.() -> Unit): Recipe =
    RecipeBuilder(base).apply(block).build()
