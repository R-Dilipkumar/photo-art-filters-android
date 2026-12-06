package com.artisan.nprstudio.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.RectF
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.artisan.nprstudio.engine.ArtSettings
import com.artisan.nprstudio.engine.GlRenderer
import com.artisan.nprstudio.engine.LabPipeline
import com.artisan.nprstudio.engine.RenderStack
import com.artisan.nprstudio.engine.ShaderCatalog
import com.artisan.nprstudio.engine.ShaderDef
import com.artisan.nprstudio.engine.ShaderParam
import com.artisan.nprstudio.lab.Adjust
import com.artisan.nprstudio.lab.AutoFix
import com.artisan.nprstudio.lab.CurveSet
import com.artisan.nprstudio.lab.FrameGeometry
import com.artisan.nprstudio.lab.FrameStyle
import com.artisan.nprstudio.lab.Options
import com.artisan.nprstudio.lab.Recipe
import com.artisan.nprstudio.lab.Stacking
import com.artisan.nprstudio.looks.Look
import com.artisan.nprstudio.looks.LookCatalog
import com.artisan.nprstudio.model.Finish
import com.artisan.nprstudio.model.PostPasses
import com.artisan.nprstudio.util.BitmapRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

enum class EditorTab(val label: String) { Looks("Looks"), Edit("Edit"), Art("Art"), Frame("Frame") }

data class EditSnapshot(
    val autoOn: Boolean = true,
    val lookId: String? = null,
    val lookStrength: Float = 1f,
    val mine: Recipe = Recipe(),
    val art: ArtSettings? = null,
    val quarterTurns: Int = 0,
    val customStampDate: LocalDate? = null
)

data class StudioState(
    val edit: EditSnapshot = EditSnapshot(),
    val autoRecipe: Recipe = Recipe(),
    val final: Recipe = Recipe(),
    val source: Bitmap? = null,
    val rendered: Bitmap? = null,
    val renderedWindow: RectF = RectF(0f, 0f, 1f, 1f),
    val hasPhoto: Boolean = false,
    val photoDate: LocalDate? = null,
    val familyIndex: Int = 0,
    val groupId: String? = null,
    val lookThumbs: Map<String, Bitmap> = emptyMap(),
    val searchQuery: String = "",
    val searchResults: List<Look> = emptyList(),
    val artCategories: List<String> = emptyList(),
    val artCategoryIndex: Int = 0,
    val artShaders: List<ShaderDef> = emptyList(),
    val artThumbs: Map<String, Bitmap> = emptyMap(),
    val busy: Boolean = false,
    val message: String? = null,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val revealToken: Int = 0
) {
    val look: Look? get() = edit.lookId?.let { LookCatalog.look(it) }
    val stampDate: LocalDate get() = edit.customStampDate ?: photoDate ?: LocalDate.now()
}

class StudioViewModel(app: Application) : AndroidViewModel(app) {

    private val artCatalog = ShaderCatalog.load(app.assets)
    private val pipeline = LabPipeline(artCatalog, app.assets)
    private val renderer = GlRenderer(artCatalog.vertexSource)
    private val thumbRenderer = GlRenderer(artCatalog.vertexSource)

    private val _state = MutableStateFlow(StudioState())
    val state: StateFlow<StudioState> = _state.asStateFlow()

    private var photoUri: Uri? = null
    private var originalSource: Bitmap? = null
    private var sourceId = 0
    private var thumbSourceReady = false
    private var lookThumbJob: Job? = null
    private var artThumbJob: Job? = null

    private val history = ArrayDeque<EditSnapshot>()
    private val future = ArrayDeque<EditSnapshot>()
    private var gestureStart: EditSnapshot? = null

    private data class RenderRequest(val edit: EditSnapshot, val auto: Recipe, val sourceId: Int)

    private val requests = MutableStateFlow<RenderRequest?>(null)

    init {
        val categories = artCatalog.categories
        _state.value = StudioState(
            artCategories = categories,
            artShaders = categories.firstOrNull()?.let { artCatalog.inCategory(it) }.orEmpty(),
            groupId = LookCatalog.families.first().groups.firstOrNull()?.id,
            message = artCatalog.problems.takeIf { it.isNotEmpty() }?.let { "Skipped ${it.size} art style file(s): ${it.first()}" }
        )
        viewModelScope.launch {
            requests.filterNotNull().collectLatest { renderPreview(it) }
        }
        viewModelScope.launch {
            try {
                useSource(BitmapRepository.generateSampleLandscape(), photoDate = null, isPhoto = false)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "GPU setup failed", e)
                _state.update { it.copy(message = "GPU setup failed: ${e.message}") }
            }
        }
    }

    fun loadPhoto(uri: Uri) {
        viewModelScope.launch {
            try {
                val (bmp, date) = withContext(Dispatchers.IO) {
                    BitmapRepository.loadAndScaleBitmap(getApplication(), uri, maxDimension = PREVIEW_MAX) to
                        BitmapRepository.readPhotoDate(getApplication(), uri)
                }
                photoUri = uri
                history.clear()
                future.clear()
                updateEdit(recordHistory = false) { it.copy(quarterTurns = 0, customStampDate = null) }
                useSource(bmp, date, isPhoto = true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Could not open $uri", e)
                _state.update { it.copy(message = "Could not open that photo") }
            }
        }
    }

    fun dismissMessage() = _state.update { it.copy(message = null) }

    fun toggleAuto() {
        updateEdit { it.copy(autoOn = !it.autoOn) }
        refreshLookThumbs(clear = true)
    }

    fun selectFamily(index: Int) {
        val family = LookCatalog.families.getOrNull(index) ?: return
        _state.update { it.copy(familyIndex = index, groupId = family.groups.firstOrNull()?.id) }
        refreshLookThumbs(clear = false)
    }

    fun selectGroup(groupId: String) {
        val group = LookCatalog.group(groupId) ?: return
        val currentVariant = _state.value.look?.variant
        val look = group.looks.firstOrNull { it.variant == currentVariant } ?: group.base
        selectLook(look.id)
    }

    fun selectLook(lookId: String) {
        val look = LookCatalog.look(lookId) ?: return
        val familyIndex = LookCatalog.families.indexOfFirst { it.name == look.family }.coerceAtLeast(0)
        val changedFamily = familyIndex != _state.value.familyIndex
        val instant = look.recipe.options.frame in INSTANT_FRAMES && _state.value.look?.groupId != look.groupId
        _state.update {
            it.copy(
                familyIndex = familyIndex,
                groupId = look.groupId,
                revealToken = if (instant) it.revealToken + 1 else it.revealToken
            )
        }
        updateEdit { it.copy(lookId = look.id) }
        if (changedFamily) refreshLookThumbs(clear = false)
    }

    fun clearLook() = updateEdit { it.copy(lookId = null) }

    fun setStrength(strength: Float) = updateGesture { it.copy(lookStrength = strength.coerceIn(0f, 1f)) }

    fun endGesture() {
        gestureStart?.let { pushHistory(it) }
        gestureStart = null
    }

    fun setAdjust(adjust: Adjust, displayed: Float) = updateGesture { edit ->
        val others = Stacking.combine(layersBelowMine(edit), clampToRange = false)
        val mine = edit.mine
        val angleOf = Adjust.ANGLE_FOR_AMOUNT[adjust]
        val amountOf = Adjust.ANGLE_FOR_AMOUNT.entries.firstOrNull { it.value == adjust }?.key
        val updated = when {
            angleOf != null -> solvePair(mine, others, amount = adjust, angle = angleOf, newAmount = displayed, newAngle = null)
            amountOf != null -> solvePair(mine, others, amount = amountOf, angle = adjust, newAmount = null, newAngle = displayed)
            else -> mine.withRaw(adjust, displayed - others[adjust])
        }
        edit.copy(mine = updated)
    }

    fun resetAdjust(adjust: Adjust) {
        updateEdit { it.copy(mine = it.mine.withRaw(adjust, 0f)) }
    }

    fun setCurves(curves: CurveSet) = updateGesture { it.copy(mine = it.mine.withCurves(curves)) }

    fun setOptions(change: (Options) -> Options) = updateEdit { it.copy(mine = it.mine.copy(options = change(it.mine.options))) }

    fun resetFrameChoices() = setOptions { it.copy(frame = null, paper = null, stamp = null, crop = null) }

    fun resetEdits() = updateEdit { it.copy(mine = Recipe()) }

    fun setStampDate(date: LocalDate?) = updateEdit { it.copy(customStampDate = date) }

    fun rotate() {
        updateEdit { it.copy(quarterTurns = (it.quarterTurns + 1) % 4) }
        val original = originalSource ?: return
        viewModelScope.launch {
            val turned = withContext(Dispatchers.Default) {
                BitmapRepository.rotated(original, _state.value.edit.quarterTurns)
            }
            applySourceBitmap(turned)
        }
    }

    fun search(query: String) {
        _state.update { it.copy(searchQuery = query, searchResults = LookCatalog.search(query).take(SEARCH_LIMIT)) }
    }

    fun undo() {
        val previous = history.removeLastOrNull() ?: return
        future.addLast(_state.value.edit)
        restore(previous)
    }

    fun redo() {
        val next = future.removeLastOrNull() ?: return
        history.addLast(_state.value.edit)
        restore(next)
    }

    fun selectArtCategory(index: Int) {
        val category = artCatalog.categories.getOrNull(index) ?: return
        _state.update { it.copy(artCategoryIndex = index, artShaders = artCatalog.inCategory(category)) }
        refreshArtThumbs()
    }

    fun selectArt(shaderId: String) {
        val def = artCatalog.byId(shaderId) ?: return
        updateEdit { edit ->
            val keep = edit.art?.takeIf { it.shaderId == shaderId }
            edit.copy(art = keep ?: ArtSettings(def.id, def.defaultValues(), def.defaultColors()))
        }
    }

    fun artOff() = updateEdit { it.copy(art = null) }

    fun setArtValue(uniform: String, value: Float) = updateGesture { edit ->
        val art = edit.art ?: return@updateGesture edit
        edit.copy(art = art.copy(values = art.values + (uniform to value)))
    }

    fun setArtColor(uniform: String, rgb: Int) = updateEdit { edit ->
        val art = edit.art ?: return@updateEdit edit
        edit.copy(art = art.copy(colors = art.colors + (uniform to rgb)))
    }

    fun setArtFinish(finish: Finish) = updateGesture { edit ->
        edit.copy(art = edit.art?.copy(finish = finish) ?: edit.art)
    }

    fun setArtPost(post: PostPasses) = updateEdit { edit -> edit.copy(art = edit.art?.copy(post = post) ?: edit.art) }

    fun resetArt() = updateEdit { edit ->
        val art = edit.art ?: return@updateEdit edit
        val def = artCatalog.byId(art.shaderId) ?: return@updateEdit edit
        edit.copy(art = ArtSettings(def.id, def.defaultValues(), def.defaultColors()))
    }

    fun surpriseArt() = updateEdit { edit ->
        val art = edit.art ?: return@updateEdit edit
        val def = artCatalog.byId(art.shaderId) ?: return@updateEdit edit
        val random = def.params.mapNotNull { p ->
            when (p) {
                is ShaderParam.Slider -> p.uniform to (p.min + (p.max - p.min) * Random.nextDouble(0.1, 0.9).toFloat())
                is ShaderParam.Toggle -> p.uniform to if (Random.nextBoolean()) 1f else 0f
                is ShaderParam.Choice -> p.uniform to Random.nextInt(p.options.size).toFloat()
                is ShaderParam.ColorPick -> null
            }
        }.toMap()
        edit.copy(art = art.copy(values = random))
    }

    fun artDef(id: String?): ShaderDef? = id?.let { artCatalog.byId(it) }

    fun export() {
        val current = _state.value
        val edit = current.edit
        val stack = stackFor(edit, current.autoRecipe, current.stampDate)
        val uri = photoUri
        viewModelScope.launch {
            _state.update { it.copy(busy = true, message = "Saving full size...") }
            val saved = try {
                GlRenderer(artCatalog.vertexSource).use { exporter ->
                    val full = withContext(Dispatchers.IO) {
                        uri?.let { BitmapRepository.loadAndScaleBitmap(getApplication(), it, maxDimension = EXPORT_MAX) }
                    } ?: originalSource ?: error("No image loaded")
                    val turned = withContext(Dispatchers.Default) { BitmapRepository.rotated(full, edit.quarterTurns) }
                    exporter.setSource(turned)
                    val output = pipeline.render(exporter, stack, turned.width, turned.height)
                    withContext(Dispatchers.IO) {
                        BitmapRepository.saveJpegToGallery(getApplication(), output, current.look?.let { slugName(it.fullName) } ?: "edit")
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Export failed", e)
                false
            }
            _state.update {
                it.copy(busy = false, message = if (saved) "Saved to Pictures/ArtisanNPR" else "Could not save the photo")
            }
        }
    }

    private fun useSource(bitmap: Bitmap, photoDate: LocalDate?, isPhoto: Boolean) {
        originalSource = bitmap
        val auto = AutoFix.analyze(BitmapRepository.pixelsForAnalysis(bitmap))
        _state.update { it.copy(autoRecipe = auto, photoDate = photoDate, hasPhoto = isPhoto) }
        viewModelScope.launch { applySourceBitmap(BitmapRepository.rotated(bitmap, _state.value.edit.quarterTurns)) }
    }

    private suspend fun applySourceBitmap(bitmap: Bitmap) {
        renderer.exclusive { setSource(bitmap) }
        sourceId++
        _state.update { it.copy(source = bitmap) }
        recompute()
        thumbSourceReady = false
        val thumbSource = thumbnailSource(bitmap)
        thumbRenderer.exclusive { setSource(thumbSource) }
        thumbSourceReady = true
        refreshLookThumbs(clear = true)
        _state.update { it.copy(artThumbs = emptyMap()) }
        refreshArtThumbs()
    }

    private fun layersBelowMine(edit: EditSnapshot): List<Pair<Recipe, Float>> {
        val layers = mutableListOf<Pair<Recipe, Float>>()
        if (edit.autoOn) layers += _state.value.autoRecipe to 1f
        edit.lookId?.let { LookCatalog.look(it) }?.let { layers += it.recipe to edit.lookStrength }
        return layers
    }

    private fun finalFor(edit: EditSnapshot, auto: Recipe): Recipe {
        val layers = mutableListOf<Pair<Recipe, Float>>()
        if (edit.autoOn) layers += auto to 1f
        edit.lookId?.let { LookCatalog.look(it) }?.let { layers += it.recipe to edit.lookStrength }
        layers += edit.mine to 1f
        return Stacking.combine(layers)
    }

    private fun stackFor(edit: EditSnapshot, auto: Recipe, stampDate: LocalDate?) =
        RenderStack(finalFor(edit, auto), edit.art, stampDate)

    private fun solvePair(
        mine: Recipe,
        others: Recipe,
        amount: Adjust,
        angle: Adjust,
        newAmount: Float?,
        newAngle: Float?
    ): Recipe {
        val shown = Stacking.combine(listOf(others to 1f, mine to 1f))
        val targetAmount = newAmount ?: shown[amount]
        val targetAngle = Math.toRadians((newAngle ?: shown[angle]).toDouble())
        val otherAngle = Math.toRadians(others[angle].toDouble())
        val x = targetAmount * cos(targetAngle) - others[amount] * cos(otherAngle)
        val y = targetAmount * sin(targetAngle) - others[amount] * sin(otherAngle)
        val mineAmount = hypot(x, y).toFloat()
        var mineAngle = Math.toDegrees(atan2(y, x)).toFloat()
        if (mineAngle < 0f) mineAngle += 360f
        return if (mineAmount < 0.05f) {
            mine.withRaw(amount, 0f).withRaw(angle, 0f)
        } else {
            mine.withRaw(amount, mineAmount).withRaw(angle, mineAngle)
        }
    }

    private fun Recipe.withRaw(adjust: Adjust, value: Float): Recipe =
        copy(values = if (kotlin.math.abs(value) < 1e-4f) values - adjust else values + (adjust to value))

    private fun updateEdit(recordHistory: Boolean = true, change: (EditSnapshot) -> EditSnapshot) {
        val before = _state.value.edit
        val after = change(before)
        if (after == before) return
        if (recordHistory) pushHistory(before)
        _state.update { it.copy(edit = after) }
        recompute()
    }

    private fun updateGesture(change: (EditSnapshot) -> EditSnapshot) {
        val before = _state.value.edit
        val after = change(before)
        if (after == before) return
        if (gestureStart == null) gestureStart = before
        _state.update { it.copy(edit = after) }
        recompute()
    }

    private fun pushHistory(snapshot: EditSnapshot) {
        if (history.lastOrNull() == snapshot) return
        history.addLast(snapshot)
        if (history.size > HISTORY_LIMIT) history.removeFirst()
        future.clear()
    }

    private fun restore(snapshot: EditSnapshot) {
        val turnsChanged = snapshot.quarterTurns != _state.value.edit.quarterTurns
        _state.update { it.copy(edit = snapshot) }
        recompute()
        if (turnsChanged) {
            val original = originalSource ?: return
            viewModelScope.launch {
                applySourceBitmap(withContext(Dispatchers.Default) { BitmapRepository.rotated(original, snapshot.quarterTurns) })
            }
        }
    }

    private fun recompute() {
        val s = _state.value
        _state.update {
            it.copy(
                final = finalFor(s.edit, s.autoRecipe),
                canUndo = history.isNotEmpty(),
                canRedo = future.isNotEmpty()
            )
        }
        requests.value = RenderRequest(s.edit, s.autoRecipe, sourceId)
    }

    private suspend fun renderPreview(request: RenderRequest) {
        val source = _state.value.source ?: return
        _state.update { it.copy(busy = true) }
        try {
            val stack = stackFor(request.edit, request.auto, _state.value.stampDate)
            val image = pipeline.render(renderer, stack, source.width, source.height)
            val options = stack.final.options.resolved()
            val geometry = FrameGeometry.compute(
                options.frame, options.crop, stack.final[Adjust.Straighten], source.width, source.height
            )
            val window = RectF(
                geometry.windowLeft / geometry.canvasWidth, geometry.windowTop / geometry.canvasHeight,
                geometry.windowRight / geometry.canvasWidth, geometry.windowBottom / geometry.canvasHeight
            )
            _state.update { it.copy(rendered = image, renderedWindow = window, busy = false) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Preview failed", e)
            _state.update { it.copy(busy = false, message = "Preview failed: ${e.message}") }
        }
    }

    private fun thumbnailSource(source: Bitmap): Bitmap {
        val crop = (minOf(source.width, source.height) * THUMB_CROP).toInt()
        val x = (source.width - crop) / 2
        val y = (source.height - crop) / 2
        val cut = Bitmap.createBitmap(source, x, y, crop, crop)
        return Bitmap.createScaledBitmap(cut, THUMB_SIZE, THUMB_SIZE, true)
    }

    private fun thumbnailScale(): Float {
        val source = _state.value.source ?: return 0.35f
        val previewPxPerSourcePx = GlRenderer.PREVIEW_SIZE / maxOf(source.width, source.height)
        val cropInPreviewPx = minOf(source.width, source.height) * THUMB_CROP * previewPxPerSourcePx
        return THUMB_SIZE / cropInPreviewPx
    }

    private fun refreshLookThumbs(clear: Boolean) {
        if (clear) _state.update { it.copy(lookThumbs = emptyMap()) }
        if (!thumbSourceReady) return
        val family = LookCatalog.families.getOrNull(_state.value.familyIndex) ?: return
        lookThumbJob?.cancel()
        lookThumbJob = viewModelScope.launch {
            val scale = thumbnailScale()
            for (group in family.groups) {
                val look = group.base
                if (look.id in _state.value.lookThumbs) continue
                try {
                    val s = _state.value
                    val layers = mutableListOf<Pair<Recipe, Float>>()
                    if (s.edit.autoOn) layers += s.autoRecipe to 1f
                    layers += look.recipe to 1f
                    val stack = RenderStack(Stacking.combine(layers), null, s.stampDate)
                    val thumb = pipeline.render(thumbRenderer, stack, THUMB_SIZE, THUMB_SIZE, scale)
                    _state.update { it.copy(lookThumbs = it.lookThumbs + (look.id to thumb)) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Thumbnail failed for ${look.id}", e)
                }
            }
        }
    }

    private fun refreshArtThumbs() {
        if (!thumbSourceReady) return
        val shaders = _state.value.artShaders
        artThumbJob?.cancel()
        artThumbJob = viewModelScope.launch {
            val scale = thumbnailScale()
            for (def in shaders) {
                if (def.id in _state.value.artThumbs) continue
                try {
                    val stack = RenderStack(Recipe(), ArtSettings(def.id, def.defaultValues(), def.defaultColors()), null)
                    val thumb = pipeline.render(thumbRenderer, stack, THUMB_SIZE, THUMB_SIZE, scale)
                    _state.update { it.copy(artThumbs = it.artThumbs + (def.id to thumb)) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Thumbnail failed for ${def.id}", e)
                }
            }
        }
    }

    private fun slugName(name: String) = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

    override fun onCleared() {
        renderer.close()
        thumbRenderer.close()
    }

    private companion object {
        const val TAG = "StudioViewModel"
        const val PREVIEW_MAX = 1280
        const val EXPORT_MAX = 3200
        const val THUMB_SIZE = 192
        const val THUMB_CROP = 0.55f
        const val HISTORY_LIMIT = 60
        const val SEARCH_LIMIT = 120
        val INSTANT_FRAMES = setOf(
            FrameStyle.Instant, FrameStyle.InstantSquare, FrameStyle.InstantMini,
            FrameStyle.InstantWide, FrameStyle.PeelApart
        )
    }
}
