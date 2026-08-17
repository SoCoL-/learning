package ru.socol.learning.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.HitboxComponent;
import ru.socol.learning.components.CityComponent;

public class CityClickSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<HitboxComponent> mHitbox = ComponentMapper.getFor(HitboxComponent.class);
    private final ComponentMapper<CityComponent> mCity = ComponentMapper.getFor(CityComponent.class);
    private final CityWindowSystem ui;
    private ImmutableArray<Entity> entities;
    private Family family = Family.all(TransformComponent.class, HitboxComponent.class, CityComponent.class).get();

    public CityClickSystem(OrthographicCamera camera, CityWindowSystem ui) {
        this.camera = camera;
        this.ui = ui;
    }

    @Override
    public void addedToEngine(Engine engine) {
        entities = engine.getEntitiesFor(family);
    }

    @Override
    public void update(float delta) {
        if (ui.isWindowOpen()) return;
        if (!Gdx.input.justTouched()) return;
        Vector3 mouseScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
        Vector3 mouseWorld = camera.unproject(mouseScreen.cpy());
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            TransformComponent t = mTransform.get(e);
            HitboxComponent hb = mHitbox.get(e);
            CityComponent cc = mCity.get(e);
            hb.polygon.setPosition(t.position.x + hb.offsetX, t.position.y + hb.offsetY);
            if (hb.polygon.contains(mouseWorld.x, mouseWorld.y)) {
                ui.open(e, t, cc);
                break;
            }
        }
    }
}
