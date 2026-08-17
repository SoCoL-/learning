package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;

public class CameraSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final float mapW, mapH;
    private final float speed;
    private CityWindowSystem uiSystem;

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
        if (uiSystem != null && uiSystem.isWindowOpen()) return;
        float moveX = 0f, moveY = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT) || Gdx.input.isKeyPressed(Input.Keys.A)) moveX -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT) || Gdx.input.isKeyPressed(Input.Keys.D)) moveX += 1;
        if (Gdx.input.isKeyPressed(Input.Keys.DOWN) || Gdx.input.isKeyPressed(Input.Keys.S)) moveY -= 1;
        if (Gdx.input.isKeyPressed(Input.Keys.UP) || Gdx.input.isKeyPressed(Input.Keys.W)) moveY += 1;
        if (moveX != 0 || moveY != 0) {
            camera.translate(moveX * speed * delta, moveY * speed * delta);
        }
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
