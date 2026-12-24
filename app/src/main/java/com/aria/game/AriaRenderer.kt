package com.aria.game

import android.opengl.GLES30
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

/** Initial OpenGL ES 3.0 renderer; not the finished game engine. */
class AriaRenderer : GLSurfaceView.Renderer {
    private var program = 0
    private var colorHandle = 0
    private lateinit var vertexBuffer: FloatBuffer
    private val vertices = floatArrayOf(
         0.0f,  0.55f, 0.0f,
        -0.48f, -0.35f, 0.0f,
         0.48f, -0.35f, 0.0f
    )
    private val mvp = FloatArray(16)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES30.glClearColor(0.055f, 0.075f, 0.10f, 1f)
        GLES30.glEnable(GLES30.GL_DEPTH_TEST)
        vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder()).asFloatBuffer()
        vertexBuffer.put(vertices).position(0)

        val vertexShader = """
            #version 300 es
            layout(location = 0) in vec3 aPosition;
            uniform mat4 uMvp;
            void main() { gl_Position = uMvp * vec4(aPosition, 1.0); }
        """.trimIndent()
        val fragmentShader = """
            #version 300 es
            precision mediump float;
            uniform vec4 uColor;
            out vec4 fragColor;
            void main() { fragColor = uColor; }
        """.trimIndent()

        program = createProgram(vertexShader, fragmentShader)
        colorHandle = GLES30.glGetUniformLocation(program, "uColor")
        Matrix.setIdentityM(mvp, 0)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES30.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT or GLES30.GL_DEPTH_BUFFER_BIT)
        if (program == 0) return
        GLES30.glUseProgram(program)
        val matrixHandle = GLES30.glGetUniformLocation(program, "uMvp")
        GLES30.glUniformMatrix4fv(matrixHandle, 1, false, mvp, 0)
        GLES30.glUniform4f(colorHandle, 0.78f, 0.62f, 0.34f, 1f)
        GLES30.glEnableVertexAttribArray(0)
        GLES30.glVertexAttribPointer(0, 3, GLES30.GL_FLOAT, false, 12, vertexBuffer)
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, 3)
        GLES30.glDisableVertexAttribArray(0)
    }

    private fun createProgram(vs: String, fs: String): Int {
        val vertex = compileShader(GLES30.GL_VERTEX_SHADER, vs)
        val fragment = compileShader(GLES30.GL_FRAGMENT_SHADER, fs)
        val result = GLES30.glCreateProgram()
        GLES30.glAttachShader(result, vertex)
        GLES30.glAttachShader(result, fragment)
        GLES30.glLinkProgram(result)
        val status = IntArray(1)
        GLES30.glGetProgramiv(result, GLES30.GL_LINK_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetProgramInfoLog(result)
            GLES30.glDeleteProgram(result)
            throw RuntimeException("OpenGL link failed: $log")
        }
        GLES30.glDeleteShader(vertex)
        GLES30.glDeleteShader(fragment)
        return result
    }

    private fun compileShader(type: Int, source: String): Int {
        val shader = GLES30.glCreateShader(type)
        GLES30.glShaderSource(shader, source)
        GLES30.glCompileShader(shader)
        val status = IntArray(1)
        GLES30.glGetShaderiv(shader, GLES30.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            val log = GLES30.glGetShaderInfoLog(shader)
            GLES30.glDeleteShader(shader)
            throw RuntimeException("OpenGL shader compile failed: $log")
        }
        return shader
    }
}
