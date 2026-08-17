package ru.socol.learning.systems;

import com.badlogic.ashley.core.*;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.Input;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.HitboxComponent;
import ru.socol.learning.components.CityComponent;

/**
 * Обработка клика по городу — игнорируем drag: считаем кликом только короткое нажатие без значительного перемещения.
 */
public class CityClickSystem extends EntitySystem {
    private final OrthographicCamera camera;
    private final ComponentMapper<TransformComponent> mTransform = ComponentMapper.getFor(TransformComponent.class);
    private final ComponentMapper<HitboxComponent> mHitbox = ComponentMapper.getFor(HitboxComponent.class);
    private final ComponentMapper<CityComponent> mCity = ComponentMapper.getFor(CityComponent.class);
    private final CityWindowSystem ui;
    private ImmutableArray<Entity> entities;
    private Family family = Family.all(TransformComponent.class, HitboxComponent.class, CityComponent.class).get();

    // press tracking
    private boolean wasDown = false;
    private final Vector3 pressWorld = new Vector3();
    private final float clickThreshold = 8f; // in world units (pixels)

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

        boolean leftPressed = Gdx.input.isButtonPressed(Input.Buttons.LEFT);

        // press start
        if (!wasDown && leftPressed) {
            Vector3 mouseScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            pressWorld.set(camera.unproject(mouseScreen.cpy()));
            wasDown = true;
            return; // don't open on press
        }

        // release
        if (wasDown && !leftPressed) {
            wasDown = false;
            Vector3 mouseScreen = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            Vector3 releaseWorld = camera.unproject(mouseScreen.cpy());
            float dx = pressWorld.x - releaseWorld.x;
            float dy = pressWorld.y - releaseWorld.y;
            float dist2 = dx*dx + dy*dy;
            if (dist2 > clickThreshold * clickThreshold) {
                // it was a drag, ignore
                return;
            }

            // treat as click: find entity under releaseWorld
            for (int i = 0; entities != null && i < entities.size(); i++) {
                Entity e = entities.get(i);
                TransformComponent t = mTransform.get(e);
                HitboxComponent hb = mHitbox.get(e);
                CityComponent cc = mCity.get(e);
                hb.polygon.setPosition(t.position.x + hb.offsetX, t.position.y + hb.offsetY);
                if (hb.polygon.contains(releaseWorld.x, releaseWorld.y)) {
                    ui.open(e, t, cc);
                    break;
                }
            }
        }
    }
}
