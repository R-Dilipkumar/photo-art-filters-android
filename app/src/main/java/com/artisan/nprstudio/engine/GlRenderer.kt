package com.artisan.nprstudio.engine

import android.graphics.Bitmap
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLExt
import android.opengl.GLES30
import android.opengl.GLUtils
import android.util.Half
import com.artisan.nprstudio.lab.UniformKind
import com.artisan.nprstudio.lab.UniformSet
import com.artisan.nprstudio.model.Finish
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.Executors

/**
 * Offscreen GLES 3.0 renderer that lives for the whole screen session.
 *
 * An EGL context is bound to one thread, so every GL call runs on a single dedicated
 * thread. The context, shaders and source texture are created once; a slider move only
 * sets uniforms and draws. Output goes into an FBO texture, so its size is free and
 * multi-pass effects can be added later.
 *
 * The source texture is mipmapped: shaders sample a pre-blurred level for wide
 * neighbourhoods, so their cost doesn't grow with export size.
 */
class GlRenderer(private val vertexSource: String) : AutoCloseable {

    private val executor = Executors.newSingleThreadExecutor { Thread(it, "npr-gl") }
    private val glThread = executor.asCoroutineDispatcher()

    private var display = EGL14.EGL_NO_DISPLAY
    private var context = EGL14.EGL_NO_CONTEXT
    private var surface = EGL14.EGL_NO_SURFACE

    private class Program(val id: Int) {
        val locations = HashMap<String, Int>()
    }

    private val programs = HashMap<String, Program>()
    private val sequence = Mutex()
    private var vao = 0
    private var srcTex = 0
    private val stageTex = IntArray(2)
    private var currentTex = 0
    private var outputTex = 0
    private var curveTex = 0
    private var fbo = 0
    private var width = 0
    private var height = 0
    private var outputWidth = 0
    private var outputHeight = 0

    /** Largest texture side this GPU accepts. 0 until the first [setSource]. */
    @Volatile
    var maxTextureSize = 0
        private set

    /** Uploads [bitmap] (must be ARGB_8888, not HARDWARE) as the image every render reads. */
    suspend fun setSource(bitmap: Bitmap) = withContext(glThread) {
        ensureEgl()
        require(bitmap.width <= maxTextureSize && bitmap.height <= maxTextureSize) {
            "${bitmap.width}x${bitmap.height} is over GL_MAX_TEXTURE_SIZE ($maxTextureSize)"
        }
        if (srcTex == 0) srcTex = newTexture()
        uploadMipmapped(srcTex, bitmap)
        resizeStages(bitmap.width, bitmap.height)
        currentTex = srcTex
        checkGl("setSource")
    }

    suspend fun <T> exclusive(block: suspend GlRenderer.() -> T): T = sequence.withLock { block() }

    suspend fun develop(key: String, fragmentSource: String, uniforms: UniformSet, curveTable: FloatArray, scale: Float? = null) =
        withContext(glThread) {
            check(srcTex != 0) { "setSource() must be called first" }
            uploadCurves(curveTable)
            val program = program(key, fragmentSource)
            val target = stageTex[0]
            drawInto(target, width, height) {
                bindInput(program, srcTex, width, height, scale)
                GLES30.glActiveTexture(GLES30.GL_TEXTURE1)
                GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, curveTex)
                applyUniforms(program, uniforms)
            }
            finishStage(target)
        }

    suspend fun art(
        shader: ShaderDef,
        fragmentSource: String,
        values: Map<String, Float>,
        colors: Map<String, Int>,
        finish: Finish,
        scale: Float? = null
    ) = withContext(glThread) {
        check(srcTex != 0) { "setSource() must be called first" }
        val program = program(shader.id, fragmentSource)
        val input = currentTex
        val target = if (input == stageTex[0]) stageTex[1] else stageTex[0]
        drawInto(target, width, height) {
            bindInput(program, input, width, height, scale)
            applyArtUniforms(program, shader, values, colors, finish)
        }
        finishStage(target)
    }

    suspend fun readStage(): Bitmap = withContext(glThread) {
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
        GLES30.glFramebufferTexture2D(
            GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, currentTex, 0
        )
        checkFramebuffer()
        readPixels(width, height)
    }

    suspend fun replaceStage(bitmap: Bitmap) = withContext(glThread) {
        require(bitmap.width == width && bitmap.height == height) {
            "Stage is ${width}x$height, got ${bitmap.width}x${bitmap.height}"
        }
        val target = if (currentTex == stageTex[0]) stageTex[1] else stageTex[0]
        uploadMipmapped(target, bitmap)
        currentTex = target
        checkGl("replaceStage")
    }

    suspend fun finish(
        key: String,
        fragmentSource: String,
        uniforms: UniformSet,
        canvasWidth: Int,
        canvasHeight: Int,
        scale: Float? = null
    ): Bitmap = withContext(glThread) {
        check(srcTex != 0) { "setSource() must be called first" }
        require(canvasWidth in 1..maxTextureSize && canvasHeight in 1..maxTextureSize) {
            "Output ${canvasWidth}x$canvasHeight is over GL_MAX_TEXTURE_SIZE ($maxTextureSize)"
        }
        val program = program(key, fragmentSource)
        resizeOutput(canvasWidth, canvasHeight)
        drawInto(outputTex, canvasWidth, canvasHeight) {
            bindInput(program, currentTex, width, height, scale)
            applyUniforms(program, uniforms)
        }
        readPixels(canvasWidth, canvasHeight)
    }

    /**
     * Renders the current source through [shader] and returns a new bitmap of the same size.
     *
     * [scale] is the size of one "preview pixel" in output pixels. By default it is
     * long side / 1280, so a 3200 px export looks like the 1280 px preview.
     */
    suspend fun render(
        shader: ShaderDef,
        fragmentSource: String,
        values: Map<String, Float>,
        colors: Map<String, Int>,
        finish: Finish,
        scale: Float? = null
    ): Bitmap {
        withContext(glThread) { currentTex = srcTex }
        art(shader, fragmentSource, values, colors, finish, scale)
        return readStage()
    }

    /** Frees GL on its own thread, then stops the thread. Safe to call from onCleared(). */
    override fun close() {
        if (executor.isShutdown) return
        executor.execute { releaseEgl() }
        executor.shutdown()
    }

    private fun program(key: String, fragmentSource: String): Program =
        programs.getOrPut(key) {
            Program(linkProgram(vertexSource, fragmentSource)).also { program ->
                GLES30.glUseProgram(program.id)
                GLES30.glUniform1i(GLES30.glGetUniformLocation(program.id, "uTexture"), 0)
                val curves = GLES30.glGetUniformLocation(program.id, "uCurves")
                if (curves >= 0) GLES30.glUniform1i(curves, 1)
            }
        }

    private fun Program.loc(name: String) = locations.getOrPut(name) { GLES30.glGetUniformLocation(id, name) }

    private fun bindInput(program: Program, input: Int, inputWidth: Int, inputHeight: Int, scale: Float?) {
        GLES30.glUseProgram(program.id)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, input)
        GLES30.glUniform2f(program.loc("uTexelSize"), 1f / inputWidth, 1f / inputHeight)
        GLES30.glUniform2f(program.loc("uResolution"), inputWidth.toFloat(), inputHeight.toFloat())
        GLES30.glUniform1f(program.loc("uScale"), scale ?: (maxOf(inputWidth, inputHeight) / PREVIEW_SIZE))
    }

    private fun applyUniforms(program: Program, uniforms: UniformSet) {
        for (u in uniforms.entries) {
            val loc = program.loc(u.name)
            if (loc < 0) continue
            val d = u.data
            when (u.kind) {
                UniformKind.Float1 -> GLES30.glUniform1f(loc, d[0])
                UniformKind.Float2 -> GLES30.glUniform2f(loc, d[0], d[1])
                UniformKind.Float3 -> GLES30.glUniform3f(loc, d[0], d[1], d[2])
                UniformKind.Float4 -> GLES30.glUniform4f(loc, d[0], d[1], d[2], d[3])
                UniformKind.Mat3 -> GLES30.glUniformMatrix3fv(loc, 1, false, d, 0)
                UniformKind.Vec3Array -> GLES30.glUniform3fv(loc, d.size / 3, d, 0)
                UniformKind.FloatArray -> GLES30.glUniform1fv(loc, d.size, d, 0)
            }
        }
    }

    private fun applyArtUniforms(
        program: Program,
        shader: ShaderDef,
        values: Map<String, Float>,
        colors: Map<String, Int>,
        finish: Finish
    ) {
        GLES30.glUniform1f(program.loc("uStrength"), finish.strength)
        GLES30.glUniform1f(program.loc("uBrightness"), finish.brightness)
        GLES30.glUniform1f(program.loc("uContrast"), finish.contrast)
        GLES30.glUniform1f(program.loc("uSaturation"), finish.saturation)
        for (p in shader.params) {
            when (p) {
                is ShaderParam.Slider -> GLES30.glUniform1f(program.loc(p.uniform), values[p.uniform] ?: p.default)
                is ShaderParam.Toggle -> GLES30.glUniform1f(
                    program.loc(p.uniform), values[p.uniform] ?: if (p.default) 1f else 0f
                )
                is ShaderParam.Choice -> GLES30.glUniform1f(
                    program.loc(p.uniform), values[p.uniform] ?: p.default.toFloat()
                )
                is ShaderParam.ColorPick -> {
                    val c = colors[p.uniform] ?: p.default
                    GLES30.glUniform3f(
                        program.loc(p.uniform),
                        ((c shr 16) and 0xFF) / 255f,
                        ((c shr 8) and 0xFF) / 255f,
                        (c and 0xFF) / 255f
                    )
                }
            }
        }
    }

    private inline fun drawInto(target: Int, targetWidth: Int, targetHeight: Int, setup: () -> Unit) {
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, fbo)
        GLES30.glFramebufferTexture2D(
            GLES30.GL_FRAMEBUFFER, GLES30.GL_COLOR_ATTACHMENT0, GLES30.GL_TEXTURE_2D, target, 0
        )
        checkFramebuffer()
        GLES30.glViewport(0, 0, targetWidth, targetHeight)
        setup()
        GLES30.glBindVertexArray(vao)

        // Draw in bands so no single GPU job runs long enough to trip the driver watchdog.
        GLES30.glEnable(GLES30.GL_SCISSOR_TEST)
        for (y in 0 until targetHeight step BAND_HEIGHT) {
            GLES30.glScissor(0, y, targetWidth, minOf(BAND_HEIGHT, targetHeight - y))
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4)
            GLES30.glFlush()
        }
        GLES30.glDisable(GLES30.GL_SCISSOR_TEST)
        GLES30.glBindVertexArray(0)
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0)
        checkGl("draw")
    }

    private fun finishStage(target: Int) {
        GLES30.glBindFramebuffer(GLES30.GL_FRAMEBUFFER, 0)
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, target)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        currentTex = target
        checkGl("mipmap")
    }

    private fun readPixels(w: Int, h: Int): Bitmap {
        // Texture row 0 is the bitmap's top row and glReadPixels row 0 maps back to it,
        // so the two flips cancel and no flip is needed.
        val buffer = ByteBuffer.allocateDirect(w * h * 4).order(ByteOrder.nativeOrder())
        GLES30.glReadPixels(0, 0, w, h, GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, buffer)
        checkGl("glReadPixels")
        buffer.rewind()
        return Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply { copyPixelsFromBuffer(buffer) }
    }

    private fun uploadMipmapped(texture: Int, bitmap: Bitmap) {
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture)
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0)
        GLES30.glGenerateMipmap(GLES30.GL_TEXTURE_2D)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
    }

    private fun uploadCurves(table: FloatArray) {
        val entries = table.size / 4
        if (curveTex == 0) curveTex = newTexture()
        val halves = ByteBuffer.allocateDirect(table.size * 2).order(ByteOrder.nativeOrder())
        for (v in table) halves.putShort(Half.toHalf(v))
        halves.rewind()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, curveTex)
        GLES30.glTexImage2D(
            GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA16F, entries, 1, 0,
            GLES30.GL_RGBA, GLES30.GL_HALF_FLOAT, halves
        )
        checkGl("uploadCurves")
    }

    private fun resizeStages(w: Int, h: Int) {
        if (w == width && h == height && stageTex[0] != 0) return
        for (i in 0..1) {
            if (stageTex[i] == 0) stageTex[i] = newTexture()
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, stageTex[i])
            GLES30.glTexImage2D(
                GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA8, w, h, 0,
                GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, null
            )
            GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR_MIPMAP_LINEAR)
        }
        if (fbo == 0) fbo = IntArray(1).also { GLES30.glGenFramebuffers(1, it, 0) }[0]
        width = w
        height = h
    }

    private fun resizeOutput(w: Int, h: Int) {
        if (w == outputWidth && h == outputHeight && outputTex != 0) return
        if (outputTex == 0) outputTex = newTexture()
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, outputTex)
        GLES30.glTexImage2D(
            GLES30.GL_TEXTURE_2D, 0, GLES30.GL_RGBA8, w, h, 0,
            GLES30.GL_RGBA, GLES30.GL_UNSIGNED_BYTE, null
        )
        outputWidth = w
        outputHeight = h
    }

    private fun checkFramebuffer() {
        val status = GLES30.glCheckFramebufferStatus(GLES30.GL_FRAMEBUFFER)
        check(status == GLES30.GL_FRAMEBUFFER_COMPLETE) { "FBO incomplete: 0x${Integer.toHexString(status)}" }
    }

    private fun ensureEgl() {
        if (context != EGL14.EGL_NO_CONTEXT) return
        try {
            display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            check(display != EGL14.EGL_NO_DISPLAY) { "eglGetDisplay failed" }
            val version = IntArray(2)
            check(EGL14.eglInitialize(display, version, 0, version, 1)) { "eglInitialize ${eglError()}" }

            val attribs = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGLExt.EGL_OPENGL_ES3_BIT_KHR,
                EGL14.EGL_SURFACE_TYPE, EGL14.EGL_PBUFFER_BIT,
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val count = IntArray(1)
            check(EGL14.eglChooseConfig(display, attribs, 0, configs, 0, 1, count, 0) && count[0] > 0) {
                "No ES 3.0 pbuffer config ${eglError()}"
            }
            val eglConfig = configs[0]!!

            context = EGL14.eglCreateContext(
                display, eglConfig, EGL14.EGL_NO_CONTEXT,
                intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 3, EGL14.EGL_NONE), 0
            )
            check(context != EGL14.EGL_NO_CONTEXT) { "eglCreateContext ${eglError()}" }

            // 1x1 dummy surface: real output goes to an FBO, so its size never matters.
            surface = EGL14.eglCreatePbufferSurface(
                display, eglConfig, intArrayOf(EGL14.EGL_WIDTH, 1, EGL14.EGL_HEIGHT, 1, EGL14.EGL_NONE), 0
            )
            check(surface != EGL14.EGL_NO_SURFACE) { "eglCreatePbufferSurface ${eglError()}" }
            check(EGL14.eglMakeCurrent(display, surface, surface, context)) { "eglMakeCurrent ${eglError()}" }

            val max = IntArray(1)
            GLES30.glGetIntegerv(GLES30.GL_MAX_TEXTURE_SIZE, max, 0)
            maxTextureSize = max[0]
            vao = createQuad()
            checkGl("ensureEgl")
        } catch (t: Throwable) {
            releaseEgl()
            throw t
        }
    }

    private fun releaseEgl() {
        if (display == EGL14.EGL_NO_DISPLAY) return
        EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
        if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
        // Destroying the context frees every GL object it owns.
        if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
        EGL14.eglReleaseThread()
        // No eglTerminate: the default display is shared with the app's UI renderer.
        display = EGL14.EGL_NO_DISPLAY
        context = EGL14.EGL_NO_CONTEXT
        surface = EGL14.EGL_NO_SURFACE
        programs.clear()
        vao = 0
        srcTex = 0
        stageTex[0] = 0
        stageTex[1] = 0
        currentTex = 0
        outputTex = 0
        curveTex = 0
        fbo = 0
        width = 0
        height = 0
        outputWidth = 0
        outputHeight = 0
    }

    private fun createQuad(): Int {
        val quad = floatArrayOf(
            -1f, -1f, 0f, 0f,
            1f, -1f, 1f, 0f,
            -1f, 1f, 0f, 1f,
            1f, 1f, 1f, 1f
        )
        val data = ByteBuffer.allocateDirect(quad.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .apply {
                put(quad)
                position(0)
            }
        val ids = IntArray(2)
        GLES30.glGenVertexArrays(1, ids, 0)
        GLES30.glGenBuffers(1, ids, 1)
        GLES30.glBindVertexArray(ids[0])
        GLES30.glBindBuffer(GLES30.GL_ARRAY_BUFFER, ids[1])
        GLES30.glBufferData(GLES30.GL_ARRAY_BUFFER, quad.size * 4, data, GLES30.GL_STATIC_DRAW)
        GLES30.glVertexAttribPointer(0, 2, GLES30.GL_FLOAT, false, 16, 0)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(1, 2, GLES30.GL_FLOAT, false, 16, 8)
        GLES30.glEnableVertexAttribArray(1)
        GLES30.glBindVertexArray(0)
        return ids[0]
    }

    private fun newTexture(): Int {
        val id = IntArray(1).also { GLES30.glGenTextures(1, it, 0) }[0]
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, id)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE)
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE)
        return id
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val ok = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, ok, 0)
        if (ok[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            GLES30.glDeleteShader(shader)
            throw IllegalStateException("Shader compile failed:\n$log")
        }
        return shader
    }

    private fun linkProgram(vertexSrc: String, fragmentSrc: String): Int {
        val vs = compileShader(GLES30.GL_VERTEX_SHADER, vertexSrc)
        val fs = try {
            compileShader(GLES30.GL_FRAGMENT_SHADER, fragmentSrc)
        } catch (e: IllegalStateException) {
            GLES30.glDeleteShader(vs)
            throw e
        }
        val program = GLES30.glCreateProgram()
        GLES30.glAttachShader(program, vs)
        GLES30.glAttachShader(program, fs)
        GLES30.glLinkProgram(program)
        // Only flagged for deletion; freed together with the program.
        GLES30.glDeleteShader(vs)
        GLES30.glDeleteShader(fs)
        val ok = IntArray(1)
        GLES30.glGetProgramiv(program, GLES30.GL_LINK_STATUS, ok, 0)
        if (ok[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(program)
            GLES30.glDeleteProgram(program)
            throw IllegalStateException("Program link failed:\n$log")
        }
        return program
    }

    private fun checkGl(op: String) {
        val err = GLES30.glGetError()
        check(err == GLES30.GL_NO_ERROR) { "$op: GL error 0x${Integer.toHexString(err)}" }
    }

    private fun eglError() = "0x" + Integer.toHexString(EGL14.eglGetError())

    companion object {
        /** Long side, in pixels, that shader sizes ("preview pixels") are designed for. */
        const val PREVIEW_SIZE = 1280f
        private const val BAND_HEIGHT = 256
    }
}
