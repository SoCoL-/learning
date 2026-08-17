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
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.ZoneComponent;
import ru.socol.learning.components.HitboxComponent;

/**
 * Renders and moves the player entity (sprite + animation) and shows a marker at the target.
 * Movement speed is affected by terrain zones (ZoneComponent.speedMultiplier) and roads.
 */
public class PlayerSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;

    private ImmutableArray<Entity> players;
    private ComponentMapper<PlayerComponent> mPlayer = ComponentMapper.getFor(PlayerComponent.class);
    private ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);

    private final float speed; // base units per second
    private final float arrivalThreshold = 2f;

    // target and movement
    private final Vector2 target = new Vector2();
    private boolean moving = false;

    // animation
    private Animation<TextureRegion> anim;
    private Texture[] createdTextures = new Texture[4];
    private float stateTime = 0f;

    public PlayerSystem(OrthographicCamera camera, float speed, SpriteBatch batch) {
        this.camera = camera;
        this.speed = speed;
        this.batch = batch;
        this.shapeRenderer = new ShapeRenderer();
        createFallbackAnimation();
    }

    private void createFallbackAnimation() {
        // create simple 4-frame circular animation with slight tint variation
        TextureRegion[] regions = new TextureRegion[4];
        int size = 24;
        for (int i = 0; i < 4; i++) {
            Pixmap pm = new Pixmap(size, size, Pixmap.Format.RGBA8888);
            float t = 0.6f + i * 0.1f;
            pm.setColor(0f, t, 0f, 1f); // varying green
            pm.fillCircle(size/2, size/2, size/2 - 2);
            pm.setColor(0f,0f,0f,0.35f);
            pm.drawCircle(size/2, size/2, size/2 - 2);
            Texture tex = new Texture(pm);
            pm.dispose();
            createdTextures[i] = tex;
            regions[i] = new TextureRegion(tex);
        }
        anim = new Animation<>(0.12f, regions);
        anim.setPlayMode(Animation.PlayMode.LOOP);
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
        stateTime += delta;
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        TransformComponent t = mTransform.get(p);
        if (t == null) return;

        float terrainMultiplier = computeTerrainMultiplier(p, t);

        if (moving) {
            float dx = target.x - t.position.x;
            float dy = target.y - t.position.y;
            float dist = (float) Math.sqrt(dx*dx + dy*dy);
            if (dist <= arrivalThreshold) {
                t.position.set(target.x, target.y);
                moving = false;
            } else {
                float mv = Math.min(speed * terrainMultiplier * delta, dist);
                t.position.x += mv * (dx / dist);
                t.position.y += mv * (dy / dist);
            }
        }

        // draw marker (pulsating) if moving
        if (moving) {
            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(new Color(1f, 0f, 0f, 0.45f));
            float pulse = 2f + Math.abs((float)Math.sin(stateTime * 6.0f)) * 3f;
            shapeRenderer.circle(target.x, target.y, pulse + 4f);
            shapeRenderer.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(Color.RED);
            shapeRenderer.circle(target.x, target.y, pulse + 4f);
            shapeRenderer.end();
        }

        // draw animated sprite using batch
        if (batch != null && anim != null) {
            TextureRegion frame = anim.getKeyFrame(stateTime);
            float fw = frame.getRegionWidth();
            float fh = frame.getRegionHeight();
            float cx = t.position.x + t.width * 0.5f;
            float cy = t.position.y + t.height * 0.5f;
            batch.setProjectionMatrix(camera.combined);
            batch.begin();
            batch.draw(frame, cx - fw/2f, cy - fh/2f);
            batch.end();
        }
    }

    private float computeTerrainMultiplier(Entity playerEntity, TransformComponent t) {
        // default multiplier is 1.0 (meadow)
        float multiplier = 1.0f;
        Engine engine = getEngine();
        if (engine == null) return multiplier;

        float px = t.position.x + t.width * 0.5f;
        float py = t.position.y + t.height * 0.5f;

        ImmutableArray<Entity> zones = engine.getEntitiesFor(Family.all(ZoneComponent.class, HitboxComponent.class).get());
        for (int i = 0; i < zones.size(); i++) {
            Entity z = zones.get(i);
            ZoneComponent zc = z.getComponent(ZoneComponent.class);
            HitboxComponent hb = z.getComponent(HitboxComponent.class);
            TransformComponent zt = z.getComponent(TransformComponent.class);
            if (hb == null || hb.polygon == null) continue;
            if (zt != null) hb.polygon.setPosition(zt.position.x + hb.offsetX, zt.position.y + hb.offsetY);
            if (hb.polygon.contains(px, py)) {
                // if multiple zones, pick the highest multiplier (e.g., road buff)
                if (zc != null) multiplier = Math.max(multiplier, zc.speedMultiplier);
            }
        }
        return multiplier;
    }

    @Override
    public void removedFromEngine(Engine engine) {
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (createdTextures != null) {
            for (Texture tex : createdTextures) {
                if (tex != null) tex.dispose();
            }
        }
    }
}
