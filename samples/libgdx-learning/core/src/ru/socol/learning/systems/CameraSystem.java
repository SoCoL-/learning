package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

/**
 * Handles camera movement: keyboard and smooth movement towards a target.
 * Dragging is handled by CameraInputProcessor which updates the target position.
 */
public class CameraSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final float mapW, mapH;
    private final float speed;
    private CityWindowSystem uiSystem;

    // smoothing target position
    private float targetX;
    private float targetY;
    private float smoothing = 6.0f; // larger -> faster follow

    public CameraSystem(OrthographicCamera camera, float mapWidth, float mapHeight, float speed) {
        this.camera = camera;
        this.mapW = mapWidth;
        this.mapH = mapHeight;
        this.speed = speed;
        this.targetX = camera.position.x;
        this.targetY = camera.position.y;
    }

    public void setUiSystem(CityWindowSystem ui) {
        this.uiSystem = ui;
    }

    // target setters/getters used by input processor
    public void setTargetPosition(float x, float y) {
        this.targetX = x;
        this.targetY = y;
    }

    public void translateTarget(float dx, float dy) {
        this.targetX += dx;
        this.targetY += dy;
    }

    public float getTargetX() { return targetX; }
    public float getTargetY() { return targetY; }

    @Override
    public void update(float delta) {
        // disable camera moves while UI window is open
        if (uiSystem != null && uiSystem.isWindowOpen()) return;

        // Keyboard movement (WASD / arrows) modifies target
        float moveX = 0f, moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (moveX != 0 || moveY != 0) {
            // translate target by keyboard input
            float dx = moveX * speed * delta;
            float dy = moveY * speed * delta;
            targetX += dx;
            targetY += dy;
        }

        // clamp target to map bounds
        float halfW = camera.viewportWidth * 0.5f * camera.zoom;
        float halfH = camera.viewportHeight * 0.5f * camera.zoom;
        float minX = halfW;
        float maxX = Math.max(mapW - halfW, halfW);
        float minY = halfH;
        float maxY = Math.max(mapH - halfH, halfH);
        targetX = MathUtils.clamp(targetX, minX, maxX);
        targetY = MathUtils.clamp(targetY, minY, maxY);

        // smooth follow: interpolate camera position towards target
        float t = MathUtils.clamp(smoothing * delta, 0f, 1f);
        camera.position.x = MathUtils.lerp(camera.position.x, targetX, t);
        camera.position.y = MathUtils.lerp(camera.position.y, targetY, t);
        camera.update();
    }
}
