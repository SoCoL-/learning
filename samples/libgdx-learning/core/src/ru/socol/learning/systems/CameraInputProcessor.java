package ru.socol.learning.systems;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

/**
 * InputAdapter that handles mouse/touch dragging to move the camera target smoothly.
 */
public class CameraInputProcessor extends InputAdapter {
    private final CameraSystem cameraSystem;
    private final OrthographicCamera camera;
    private final Vector3 dragStartMouse = new Vector3();
    private final Vector2 dragStartCam = new Vector2();
    private int draggingPointer = -1;

    public CameraInputProcessor(CameraSystem cameraSystem, OrthographicCamera camera) {
        this.cameraSystem = cameraSystem;
        this.camera = camera;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        // start drag only for left mouse button (button == 0)
        if (button == 0) {
            // record world coords and current target
            Vector3 world = camera.unproject(new Vector3(screenX, screenY, 0));
            dragStartMouse.set(world);
            dragStartCam.set(cameraSystem.getTargetX(), cameraSystem.getTargetY());
            draggingPointer = pointer;
            return true; // consume event
        }
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        if (pointer != draggingPointer) return false;
        Vector3 world = camera.unproject(new Vector3(screenX, screenY, 0));
        float dx = dragStartMouse.x - world.x;
        float dy = dragStartMouse.y - world.y;
        cameraSystem.setTargetPosition(dragStartCam.x + dx, dragStartCam.y + dy);
        return true;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        if (pointer != draggingPointer) return false;
        draggingPointer = -1;
        return true;
    }
}
