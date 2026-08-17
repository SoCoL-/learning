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

import java.util.ArrayList;
import java.util.List;

/**
 * Renders and moves the player entity (sprite + animation) and shows a marker at the target.
 * Movement speed is affected by terrain zones (ZoneComponent.speedMultiplier) and roads via NavigationSystem.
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

    // path following
    private List<Vector2> path = null;
    private int pathIndex = 0;

    // navigation
    private NavigationSystem navigationSystem = null;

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

    public void setNavigationSystem(NavigationSystem nav) {
        this.navigationSystem = nav;
    }

    public void setTarget(float x, float y) {
        target.set(x, y);
        if (navigationSystem != null) {
            Entity p = players != null && players.size() > 0 ? players.first() : null;
            if (p != null) {
                TransformComponent t = mTransform.get(p);
                if (t != null) {
                    Vector2 from = new Vector2(t.position.x + t.width * 0.5f, t.position.y + t.height * 0.5f);
                    List<Vector2> result = navigationSystem.findPath(from, target);
                    if (result != null && result.size() > 0) {
                        this.path = result;
                        this.pathIndex = 0;
                        this.moving = true;
                        Gdx.app.log("PlayerSystem", "Path found with " + path.size() + " points. Following path.");
                        return;
                    }
                }
            }
        }
        // fallback: direct move
        this.path = null;
        this.pathIndex = 0;
        this.moving = true;
        Gdx.app.log("PlayerSystem", "Player target set to: " + x + "," + y + " (direct)");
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
            Vector2 currentTarget = null;
            if (path != null && pathIndex < path.size()) {
                currentTarget = path.get(pathIndex);
            } else {
                currentTarget = target;
            }

            float dx = currentTarget.x - t.position.x;
            float dy = currentTarget.y - t.position.y;
            float dist = (float) Math.sqrt(dx*dx + dy*dy);
            if (dist <= arrivalThreshold) {
                if (path != null && pathIndex < path.size() - 1) {
                    pathIndex++;
                } else {
                    t.position.set(currentTarget.x, currentTarget.y);
                    moving = false;
                }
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
            // optional: draw path for debug
            if (path != null) {
                for (int i = 0; i < path.size(); i++) {
                    Vector2 v = path.get(i);
                    batch.draw(frame, v.x - fw/2f, v.y - fh/2f);
                }
            }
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
