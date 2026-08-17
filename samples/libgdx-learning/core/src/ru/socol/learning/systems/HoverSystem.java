package ru.socol.learning.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.HoverComponent;
import ru.socol.learning.components.HitboxComponent;

public class HoverSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<HoverComponent> mHover = ComponentMapper.getFor(HoverComponent.class);
    private final ComponentMapper<HitboxComponent> mHitbox = ComponentMapper.getFor(HitboxComponent.class);

    private ImmutableArray<Entity> entities;
    private Family family = Family.all(TransformComponent.class, HitboxComponent.class, HoverComponent.class).get();

    public HoverSystem(OrthographicCamera camera) {
        this.camera = camera;
    }

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(family);
    }

    @Override
    public void update(float delta) {
        if (entities == null || entities.size() == 0) return;
        Vector3 mouseScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        Vector3 mouseWorld = camera.unproject(mouseScreen.cpy());
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            TransformComponent t = mTransform.get(e);
            HitboxComponent hb = mHitbox.get(e);
            HoverComponent hover = mHover.get(e);
            hb.polygon.setPosition(t.position.x + hb.offsetX, t.position.y + hb.offsetY);
            hover.hovered = hb.polygon.contains(mouseWorld.x, mouseWorld.y);
        }
    }
}
