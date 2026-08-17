package ru.socol.learning.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.TransformComponent;

/**
 * Renders and moves the player entity (simple green circle placeholder).
 */
public class PlayerSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private ShapeRenderer shapeRenderer;

    private ImmutableArray<Entity> players;
    private ComponentMapper<PlayerComponent> mPlayer = ComponentMapper.getFor(PlayerComponent.class);
    private ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);

    private final float speed; // units per second
    private final float arrivalThreshold = 2f;

    // per-player target storage is kept in component map keyed by entity index; for simplicity we track only the first player
    private final Vector2 target = new Vector2();
    private boolean moving = false;

    public PlayerSystem(OrthographicCamera camera, float speed) {
        this.camera = camera;
        this.speed = speed;
        this.shapeRenderer = new ShapeRenderer();
    }

    @Override
    public void addedToEngine(Engine engine) {
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, TransformComponent.class).get());
    }

    public void setTarget(float x, float y) {
        target.set(x, y);
        moving = true;
        Gdx.app.log("PlayerSystem", "Player target set to: " + x + "," + y);
    }

    @Override
    public void update(float delta) {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        TransformComponent t = mTransform.get(p);
        if (t == null) return;

        if (moving) {
            float dx = target.x - t.position.x;
            float dy = target.y - t.position.y;
            float dist = (float) Math.sqrt(dx*dx + dy*dy);
            if (dist <= arrivalThreshold) {
                t.position.set(target.x, target.y);
                moving = false;
            } else {
                float mv = Math.min(speed * delta, dist);
                t.position.x += mv * (dx / dist);
                t.position.y += mv * (dy / dist);
            }
        }

        // draw player as filled green circle
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.FOREST);
        float radius = 10f;
        shapeRenderer.circle(t.position.x + t.width * 0.5f, t.position.y + t.height * 0.5f, radius);
        shapeRenderer.end();

        // outline
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.BLACK);
        shapeRenderer.circle(t.position.x + t.width * 0.5f, t.position.y + t.height * 0.5f, radius);
        shapeRenderer.end();
    }

    @Override
    public void removedFromEngine(Engine engine) {
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}
