package ru.socol.learning.systems;

import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

/**
 * Input processor that handles right-click to move the player.
 */
public class PlayerInputProcessor extends InputAdapter {
    private final PlayerSystem playerSystem;
    private final OrthographicCamera camera;

    public PlayerInputProcessor(PlayerSystem playerSystem, OrthographicCamera camera) {
        this.playerSystem = playerSystem;
        this.camera = camera;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        if (button == Input.Buttons.RIGHT) {
            Vector3 world = camera.unproject(new Vector3(screenX, screenY, 0));
            playerSystem.setTarget(world.x, world.y);
            return true;
        }
        return false;
    }
}
