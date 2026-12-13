
package com.realwar.game;

import android.opengl.GLES30;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class GameRenderer implements GLSurfaceView.Renderer {

    private final float[] projection = new float[16];
    private final float[] view = new float[16];
    private final float[] model = new float[16];
    private final float[] mvp = new float[16];

    private FloatBuffer cubeBuffer;
    private FloatBuffer groundBuffer;

    private int program;
    private int positionHandle;
    private int mvpHandle;
    private int colorHandle;

    private float yaw = 0f;
    private float pitch = 0f;

    private static final String VERTEX_SHADER =
            "#version 300 es\n" +
            "in vec3 aPosition;\n" +
            "uniform mat4 uMVP;\n" +
            "void main() {\n" +
            "    gl_Position = uMVP * vec4(aPosition, 1.0);\n" +
            "}";

    private static final String FRAGMENT_SHADER =
            "#version 300 es\n" +
            "precision mediump float;\n" +
            "uniform vec4 uColor;\n" +
            "out vec4 fragColor;\n" +
            "void main() {\n" +
            "    fragColor = uColor;\n" +
            "}";

    private final float[] cube = {
            -1,-1, 1,  1,-1, 1,  1, 1, 1,
            -1,-1, 1,  1, 1, 1, -1, 1, 1,

             1,-1,-1, -1,-1,-1, -1, 1,-1,
             1,-1,-1, -1, 1,-1,  1, 1,-1,

            -1,-1,-1, -1,-1, 1, -1, 1, 1,
            -1,-1,-1, -1, 1, 1, -1, 1,-1,

             1,-1, 1,  1,-1,-1,  1, 1,-1,
             1,-1, 1,  1, 1,-1,  1, 1, 1,

            -1,1,1,  1,1,1,  1,1,-1,
            -1,1,1,  1,1,-1, -1,1,-1,

            -1,-1,-1,  1,-1,-1,  1,-1,1,
            -1,-1,-1,  1,-1,1, -1,-1,1
    };

    private final float[] ground = {
            -20f,0f,-20f, 20f,0f,-20f, 20f,0f,20f,
            -20f,0f,-20f, 20f,0f,20f, -20f,0f,20f
    };

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES30.glClearColor(0.055f, 0.075f, 0.11f, 1f);
        GLES30.glEnable(GLES30.GL_DEPTH_TEST);

        cubeBuffer = createBuffer(cube);
        groundBuffer = createBuffer(ground);

        int vertex = compileShader(
                GLES30.GL_VERTEX_SHADER, VERTEX_SHADER
        );

        int fragment = compileShader(
                GLES30.GL_FRAGMENT_SHADER, FRAGMENT_SHADER
        );

        program = GLES30.glCreateProgram();
        GLES30.glAttachShader(program, vertex);
        GLES30.glAttachShader(program, fragment);
        GLES30.glLinkProgram(program);

        int[] status = new int[1];
        GLES30.glGetProgramiv(
                program,
                GLES30.GL_LINK_STATUS,
                status,
                0
        );

        if (status[0] == 0) {
            throw new RuntimeException(
                    "Shader link error: " +
                    GLES30.glGetProgramInfoLog(program)
            );
        }

        positionHandle = GLES30.glGetAttribLocation(
                program, "aPosition"
        );

        mvpHandle = GLES30.glGetUniformLocation(
                program, "uMVP"
        );

        colorHandle = GLES30.glGetUniformLocation(
                program, "uColor"
        );
    }

    private int compileShader(int type, String source) {
        int shader = GLES30.glCreateShader(type);
        GLES30.glShaderSource(shader, source);
        GLES30.glCompileShader(shader);

        int[] status = new int[1];
        GLES30.glGetShaderiv(
                shader,
                GLES30.GL_COMPILE_STATUS,
                status,
                0
        );

        if (status[0] == 0) {
            throw new RuntimeException(
                    "Shader error: " +
                    GLES30.glGetShaderInfoLog(shader)
            );
        }

        return shader;
    }

    private FloatBuffer createBuffer(float[] data) {
        ByteBuffer bytes = ByteBuffer.allocateDirect(
                data.length * 4
        );

        bytes.order(ByteOrder.nativeOrder());

        FloatBuffer buffer = bytes.asFloatBuffer();
        buffer.put(data);
        buffer.position(0);

        return buffer;
    }

    @Override
    public void onSurfaceChanged(
            GL10 gl, int width, int height
    ) {
        GLES30.glViewport(0, 0, width, height);

        float ratio = (float) width / Math.max(height, 1);

        Matrix.perspectiveM(
                projection, 0, 65f, ratio, 0.1f, 100f
        );
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES30.glClear(
                GLES30.GL_COLOR_BUFFER_BIT |
                GLES30.GL_DEPTH_BUFFER_BIT
        );

        GLES30.glUseProgram(program);

        float y = (float) Math.sin(
                Math.toRadians(pitch)
        ) * 5f;

        float z = 7f;

        Matrix.setLookAtM(
                view, 0,
                0f, 2f + y, z,
                0f, 1f, 0f,
                0f, 1f, 0f
        );

        Matrix.rotateM(
                view, 0, yaw, 0f, 1f, 0f
        );

        drawGround();

        drawCube(-3f, 1f, -3f, 2f, 2f, 2f,
                0.35f, 0.39f, 0.44f);

        drawCube(3f, 1f, -4f, 2f, 2f, 2f,
                0.42f, 0.44f, 0.47f);

        drawCube(0f, 1f, -7f, 3f, 2f, 2f,
                0.30f, 0.34f, 0.39f);

        drawCube(-5f, 0.5f, 2f, 1f, 1f, 1f,
                0.19f, 0.35f, 0.23f);

        drawCube(5f, 0.5f, 1f, 1f, 1f, 1f,
                0.19f, 0.35f, 0.23f);
    }

    private void drawGround() {
        Matrix.setIdentityM(model, 0);
        Matrix.multiplyMM(mvp, 0, view, 0, model, 0);
        Matrix.multiplyMM(
                mvp, 0, projection, 0, mvp, 0
        );

        GLES30.glUniformMatrix4fv(
                mvpHandle, 1, false, mvp, 0
        );

        GLES30.glUniform4f(
                colorHandle, 0.18f, 0.22f, 0.19f, 1f
        );

        GLES30.glEnableVertexAttribArray(positionHandle);

        GLES30.glVertexAttribPointer(
                positionHandle, 3,
                GLES30.GL_FLOAT, false, 0,
                groundBuffer
        );

        GLES30.glDrawArrays(
                GLES30.GL_TRIANGLES, 0, 6
        );

        GLES30.glDisableVertexAttribArray(positionHandle);
    }

    private void drawCube(
            float x, float y, float z,
            float sx, float sy, float sz,
            float r, float g, float b
    ) {
        Matrix.setIdentityM(model, 0);
        Matrix.translateM(model, 0, x, y, z);
        Matrix.scaleM(model, 0, sx, sy, sz);

        Matrix.multiplyMM(mvp, 0, view, 0, model, 0);
        Matrix.multiplyMM(
                mvp, 0, projection, 0, mvp, 0
        );

        GLES30.glUniformMatrix4fv(
                mvpHandle, 1, false, mvp, 0
        );

        GLES30.glUniform4f(
                colorHandle, r, g, b, 1f
        );

        GLES30.glEnableVertexAttribArray(positionHandle);

        GLES30.glVertexAttribPointer(
                positionHandle, 3,
                GLES30.GL_FLOAT, false, 0,
                cubeBuffer
        );

        GLES30.glDrawArrays(
                GLES30.GL_TRIANGLES, 0, 36
        );

        GLES30.glDisableVertexAttribArray(positionHandle);
    }

    public void rotateCamera(float dx, float dy) {
        yaw += dx;
        pitch += dy;

        pitch = Math.max(-35f, Math.min(35f, pitch));
    }
}
