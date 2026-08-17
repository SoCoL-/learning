package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;

/**
 * Обрабатывает управление камерой, клавишами и перетаскиванием мышью.
 */
public class CameraSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final float mapW, mapH;
    private final float speed;
    private CityWindowSystem uiSystem;

    // dragging state
    private boolean dragging = false;
    private final Vector3 dragStartMouse = new Vector3();
    private final Vector2 dragStartCam = new Vector2();

    public CameraSystem(OrthographicCamera camera, float mapWidth, float mapHeight, float speed) {
        this.camera = camera;
        this.mapW = mapWidth;
        this.mapH = mapHeight;
        this.speed = speed;
    }

    public void setUiSystem(CityWindowSystem ui) {
        this.uiSystem = ui;
    }

    @Override
    public void update(float delta) {
        // disable camera moves while UI window is open
        if (uiSystem != null && uiSystem.isWindowOpen()) return;

        // Keyboard movement (WASD / arrows)
        float moveX = 0f, moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (moveX != 0 || moveY != 0) {
            camera.translate(moveX * speed * delta, moveY * speed * delta);
        }

        // Mouse dragging with left button
        // When left button is just pressed - start dragging
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            // record start mouse world position and camera position
            Vector3 mouseScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            Vector3 mouseWorld = camera.unproject(mouseScreen.cpy());
            dragStartMouse.set(mouseWorld);
            dragStartCam.set(camera.position.x, camera.position.y);
            dragging = true;
        }

        // If left button released -> stop dragging
        if (Gdx.input.isButtonJustReleased(Input.Buttons.LEFT)) {
            dragging = false;
        }

        if (dragging && Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
            Vector3 currScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            Vector3 currWorld = camera.unproject(currScreen.cpy());
            // delta = dragStartMouse - currWorld (we want the camera to move opposite to mouse)
            float dx = dragStartMouse.x - currWorld.x;
            float dy = dragStartMouse.y - currWorld.y;
            camera.position.x = dragStartCam.x + dx;
            camera.position.y = dragStartCam.y + dy;
        }

        // clamp camera to map bounds
        float halfW = camera.viewportWidth * 0.5f * camera.zoom;
        float halfH = camera.viewportHeight * 0.5f * camera.zoom;
        float minX = halfW;
        float maxX = Math.max(mapW - halfW, halfW);
        float minY = halfH;
        float maxY = Math.max(mapH - halfH, halfH);
        camera.position.x = MathUtils.clamp(camera.position.x, minX, maxX);
        camera.position.y = MathUtils.clamp(camera.position.y, minY, maxY);
        camera.update();
    }
}
