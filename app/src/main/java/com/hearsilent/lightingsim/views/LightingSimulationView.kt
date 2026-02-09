package com.hearsilent.lightingsim.views

import android.content.Context
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.util.AttributeSet
import com.hearsilent.lightingsim.R
import java.io.BufferedReader
import java.io.InputStreamReader
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

class LightingSimulationView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : GLSurfaceView(context, attrs) {

    private val renderer: LightingRenderer

    var intensity: Float = 1.5f
        set(value) {
            field = value
            requestRender()
        }

    var disperse: Float = 0.5f
        set(value) {
            field = value
            requestRender()
        }

    var beamRotation: Float = 0f
        set(value) {
            field = value
            requestRender()
        }

    var radius: Float = 30f
        set(value) {
            field = value
            requestRender()
        }

    init {
        setEGLContextClientVersion(2)
        renderer = LightingRenderer(context)
        setRenderer(renderer)
        renderMode = RENDERMODE_WHEN_DIRTY
    }

    inner class LightingRenderer(private val context: Context) : Renderer {
        private var program = 0
        private var positionHandle = 0
        private var texCoordHandle = 0
        private var resolutionHandle = 0
        private var intensityHandle = 0
        private var disperseHandle = 0
        private var rotationHandle = 0
        private var radiusHandle = 0

        private lateinit var vertexBuffer: FloatBuffer
        private lateinit var texCoordBuffer: FloatBuffer

        private var width = 0f
        private var height = 0f

        // Full screen quad vertices
        private val vertices = floatArrayOf(
            -1f, -1f,
            1f, -1f,
            -1f, 1f,
            1f, 1f
        )

        // Texture coordinates
        private val texCoords = floatArrayOf(
            0f, 0f,
            1f, 0f,
            0f, 1f,
            1f, 1f
        )

        override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
            GLES20.glClearColor(0f, 0f, 0f, 1f)

            // Create buffers
            vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).run {
                order(ByteOrder.nativeOrder())
                asFloatBuffer().apply {
                    put(vertices)
                    position(0)
                }
            }

            texCoordBuffer = ByteBuffer.allocateDirect(texCoords.size * 4).run {
                order(ByteOrder.nativeOrder())
                asFloatBuffer().apply {
                    put(texCoords)
                    position(0)
                }
            }

            // Load shaders
            val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, R.raw.vertex_shader)
            val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, R.raw.fragment_shader)

            // Create program
            program = GLES20.glCreateProgram().also {
                GLES20.glAttachShader(it, vertexShader)
                GLES20.glAttachShader(it, fragmentShader)
                GLES20.glLinkProgram(it)
            }

            // Get handles
            positionHandle = GLES20.glGetAttribLocation(program, "a_Position")
            texCoordHandle = GLES20.glGetAttribLocation(program, "a_TexCoord")
            resolutionHandle = GLES20.glGetUniformLocation(program, "u_resolution")
            intensityHandle = GLES20.glGetUniformLocation(program, "u_intensity")
            disperseHandle = GLES20.glGetUniformLocation(program, "u_disperse")
            rotationHandle = GLES20.glGetUniformLocation(program, "u_rotation")
            radiusHandle = GLES20.glGetUniformLocation(program, "u_radius")
        }

        override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
            GLES20.glViewport(0, 0, width, height)
            this.width = width.toFloat()
            this.height = height.toFloat()
        }

        override fun onDrawFrame(gl: GL10?) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)

            GLES20.glUseProgram(program)

            // Set vertex attributes
            GLES20.glEnableVertexAttribArray(positionHandle)
            GLES20.glVertexAttribPointer(positionHandle, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer)

            GLES20.glEnableVertexAttribArray(texCoordHandle)
            GLES20.glVertexAttribPointer(
                texCoordHandle,
                2,
                GLES20.GL_FLOAT,
                false,
                0,
                texCoordBuffer
            )

            // Set uniforms
            GLES20.glUniform2f(resolutionHandle, width, height)
            GLES20.glUniform1f(intensityHandle, intensity)
            GLES20.glUniform1f(disperseHandle, disperse)
            GLES20.glUniform1f(rotationHandle, beamRotation)
            GLES20.glUniform1f(radiusHandle, radius)

            // Draw
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            GLES20.glDisableVertexAttribArray(positionHandle)
            GLES20.glDisableVertexAttribArray(texCoordHandle)
        }

        private fun loadShader(type: Int, resourceId: Int): Int {
            val shader = GLES20.glCreateShader(type)
            val source = context.resources.openRawResource(resourceId).use { inputStream ->
                BufferedReader(InputStreamReader(inputStream)).use { it.readText() }
            }
            GLES20.glShaderSource(shader, source)
            GLES20.glCompileShader(shader)
            return shader
        }
    }
}
