package com.artisan.nprstudio.lab

import kotlin.math.sqrt

data class CurvePoint(val x: Float, val y: Float)

data class Curve(val points: List<CurvePoint>) {

    val isIdentity: Boolean
        get() = points.all { kotlin.math.abs(it.x - it.y) < 1e-4f }

    private val tangents: FloatArray by lazy { monotoneTangents(points) }

    fun eval(x: Float): Float {
        val first = points.first()
        val last = points.last()
        if (x <= first.x) return first.y
        if (x >= last.x) return last.y
        var segment = 0
        while (segment < points.size - 2 && x > points[segment + 1].x) segment++
        val p0 = points[segment]
        val p1 = points[segment + 1]
        val width = p1.x - p0.x
        if (width <= 1e-6f) return p1.y
        val u = (x - p0.x) / width
        val u2 = u * u
        val u3 = u2 * u
        val h00 = 2 * u3 - 3 * u2 + 1
        val h10 = u3 - 2 * u2 + u
        val h01 = -2 * u3 + 3 * u2
        val h11 = u3 - u2
        return h00 * p0.y + h10 * width * tangents[segment] + h01 * p1.y + h11 * width * tangents[segment + 1]
    }

    fun withPoint(index: Int, point: CurvePoint): Curve =
        of(points.toMutableList().also { it[index] = point })

    fun withAdded(point: CurvePoint): Curve = of(points + point)

    fun withoutPoint(index: Int): Curve =
        if (points.size <= 2) this else of(points.filterIndexed { i, _ -> i != index })

    companion object {
        val IDENTITY = Curve(listOf(CurvePoint(0f, 0f), CurvePoint(1f, 1f)))

        fun of(raw: List<CurvePoint>): Curve {
            val sorted = raw
                .map { CurvePoint(it.x.coerceIn(0f, 1f), it.y.coerceIn(0f, 1f)) }
                .sortedBy { it.x }
            val kept = mutableListOf<CurvePoint>()
            for (p in sorted) {
                if (kept.isNotEmpty() && p.x - kept.last().x < 0.01f) kept[kept.lastIndex] = p else kept += p
            }
            return when (kept.size) {
                0 -> IDENTITY
                1 -> Curve(listOf(CurvePoint(0f, kept[0].y), CurvePoint(1f, kept[0].y)))
                else -> Curve(kept)
            }
        }

        fun parse(spec: String): Curve {
            val points = spec.trim().split(Regex("\\s+")).map { pair ->
                val parts = pair.split(',')
                require(parts.size == 2) { "Curve point must be x,y: '$pair' in '$spec'" }
                CurvePoint(parts[0].toFloat() / 255f, parts[1].toFloat() / 255f)
            }
            require(points.size >= 2) { "Curve needs at least 2 points: '$spec'" }
            return of(points)
        }

        private fun monotoneTangents(points: List<CurvePoint>): FloatArray {
            val n = points.size
            val tangents = FloatArray(n)
            if (n < 2) return tangents
            val secants = FloatArray(n - 1) { i ->
                val dx = points[i + 1].x - points[i].x
                if (dx <= 1e-6f) 0f else (points[i + 1].y - points[i].y) / dx
            }
            tangents[0] = secants[0]
            tangents[n - 1] = secants[n - 2]
            for (i in 1 until n - 1) {
                tangents[i] = if (secants[i - 1] * secants[i] <= 0f) 0f else (secants[i - 1] + secants[i]) / 2f
            }
            for (i in 0 until n - 1) {
                if (secants[i] == 0f) {
                    tangents[i] = 0f
                    tangents[i + 1] = 0f
                    continue
                }
                val a = tangents[i] / secants[i]
                val b = tangents[i + 1] / secants[i]
                val lengthSquared = a * a + b * b
                if (lengthSquared > 9f) {
                    val tau = 3f / sqrt(lengthSquared)
                    tangents[i] = tau * a * secants[i]
                    tangents[i + 1] = tau * b * secants[i]
                }
            }
            return tangents
        }
    }
}

enum class CurveChannel(val label: String) { Master("RGB"), Red("Red"), Green("Green"), Blue("Blue") }

data class CurveSet(
    val master: Curve = Curve.IDENTITY,
    val red: Curve = Curve.IDENTITY,
    val green: Curve = Curve.IDENTITY,
    val blue: Curve = Curve.IDENTITY
) {
    val isIdentity: Boolean
        get() = master.isIdentity && red.isIdentity && green.isIdentity && blue.isIdentity

    operator fun get(channel: CurveChannel): Curve = when (channel) {
        CurveChannel.Master -> master
        CurveChannel.Red -> red
        CurveChannel.Green -> green
        CurveChannel.Blue -> blue
    }

    fun with(channel: CurveChannel, curve: Curve): CurveSet = when (channel) {
        CurveChannel.Master -> copy(master = curve)
        CurveChannel.Red -> copy(red = curve)
        CurveChannel.Green -> copy(green = curve)
        CurveChannel.Blue -> copy(blue = curve)
    }
}
