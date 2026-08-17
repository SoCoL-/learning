package ru.socol.learning.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.systems.IteratingSystem;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.TextureComponent;
import ru.socol.learning.components.HoverComponent;
import ru.socol.learning.components.HitboxComponent;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.Engine;

public class RenderingSystem extends IteratingSystem {
    private SpriteBatch batch;
    private OrthographicCamera camera;
    private ShapeRenderer shapeRenderer = new ShapeRenderer();
    private ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);
    private ComponentMapper<TextureComponent> mTexture = ComponentMapper.getFor(TextureComponent.class);
    private ComponentMapper<HoverComponent> mHover = ComponentMapper.getFor(HoverComponent.class);
    private ComponentMapper<HitboxComponent> mHitbox = ComponentMapper.getFor(HitboxComponent.class);

    public RenderingSystem(SpriteBatch batch, OrthographicCamera camera) {
        super(Family.all(TransformComponent.class, TextureComponent.class).get());
        this.batch = batch;
        this.camera = camera;
    }

    @Override
    public void update(float deltaTime) {
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        super.update(deltaTime);
        batch.end();

        Engine engine = getEngine();
        if (engine == null) return;
        ImmutableArray<Entity> hits = engine.getEntitiesFor(Family.all(TransformComponent.class, HitboxComponent.class).get());
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        for (Entity e : hits) {
            TransformComponent t = mTransform.get(e);
            HitboxComponent hb = mHitbox.get(e);
            HoverComponent hover = mHover.get(e);
            hb.polygon.setPosition(t.position.x + hb.offsetX, t.position.y + hb.offsetY);
            if (hover != null && hover.hovered) shapeRenderer.setColor(Color.GOLD);
            else shapeRenderer.setColor(new Color(1f,0f,0f,0.6f));
            shapeRenderer.polygon(hb.polygon.getTransformedVertices());
        }
        shapeRenderer.end();
    }

    @Override
    protected void processEntity(Entity entity, float deltaTime) {
        TransformComponent t = mTransform.get(entity);
        TextureComponent tex = mTexture.get(entity);
        HoverComponent hc = mHover.get(entity);
        if (hc != null && hc.hovered) {
            batch.setColor(Color.GOLD);
            batch.draw(tex.region, t.position.x - 4, t.position.y - 4, t.width + 8, t.height + 8);
        } else {
            batch.setColor(Color.WHITE);
            batch.draw(tex.region, t.position.x, t.position.y, t.width, t.height);
        }
        batch.setColor(Color.WHITE);
    }

    public void dispose() {
        shapeRenderer.dispose();
    }
}
