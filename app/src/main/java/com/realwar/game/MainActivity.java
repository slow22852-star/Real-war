
package com.realwar.game;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.view.MotionEvent;

public class MainActivity extends Activity {

    private GLSurfaceView surfaceView;
    private GameRenderer renderer;
    private float lastX;
    private float lastY;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        surfaceView = new GLSurfaceView(this);
        surfaceView.setEGLContextClientVersion(3);

        renderer = new GameRenderer();
        surfaceView.setRenderer(renderer);

        surfaceView.setRenderMode(
                GLSurfaceView.RENDERMODE_CONTINUOUSLY
        );

        setContentView(surfaceView);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastX = event.getX();
                lastY = event.getY();
                return true;

            case MotionEvent.ACTION_MOVE:
                float deltaX = event.getX() - lastX;
                float deltaY = event.getY() - lastY;

                renderer.rotateCamera(
                        deltaX * 0.3f,
                        deltaY * 0.3f
                );

                lastX = event.getX();
                lastY = event.getY();
                return true;
        }

        return true;
    }

    @Override
    protected void onPause() {
        super.onPause();
        surfaceView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        surfaceView.onResume();
    }
}
