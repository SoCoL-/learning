package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.OrthographicCamera;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.HitboxComponent;
import ru.socol.learning.components.CityComponent;
import ru.socol.learning.components.ForestComponent;
import ru.socol.learning.components.QuarryComponent;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.InventoryComponent;

/**
 * ProximitySystem: detects when player enters/exits city/forest/quarry hitboxes and opens/closes windows.
 */
public class ProximitySystem extends EntitySystem {
    private final CityWindowSystem cityWindow;
    private final ForestWindowSystem forestWindow;
    private final QuarryWindowSystem quarryWindow;
    private Engine engine;

    private Entity currentZone = null; // entity player is in (city or forest or quarry)

    private ComponentMapper<TransformComponent> mTrans = ComponentMapper.getFor(TransformComponent.class);
    private ComponentMapper<HitboxComponent> mHit = ComponentMapper.getFor(HitboxComponent.class);
    private ComponentMapper<CityComponent> mCity = ComponentMapper.getFor(CityComponent.class);
    private ComponentMapper<ForestComponent> mForest = ComponentMapper.getFor(ForestComponent.class);
    private ComponentMapper<QuarryComponent> mQuarry = ComponentMapper.getFor(QuarryComponent.class);

    public ProximitySystem(CityWindowSystem cityWindow, ForestWindowSystem forestWindow, QuarryWindowSystem quarryWindow) {
        this.cityWindow = cityWindow;
        this.forestWindow = forestWindow;
        this.quarryWindow = quarryWindow;
    }

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
    }

    @Override
    public void update(float delta) {
        ImmutableArray<Entity> players = engine.getEntitiesFor(Family.all(PlayerComponent.class, TransformComponent.class).get());
        if (players == null || players.size() == 0) return;
        Entity player = players.first();
        TransformComponent pt = mTrans.get(player);
        if (pt == null) return;
        float px = pt.position.x + pt.width * 0.5f;
        float py = pt.position.y + pt.height * 0.5f;

        // search for any zone under player
        ImmutableArray<Entity> zones = engine.getEntitiesFor(Family.all(HitboxComponent.class).get());
        Entity found = null;
        for (int i = 0; i < zones.size(); i++) {
            Entity z = zones.get(i);
            HitboxComponent hb = mHit.get(z);
            if (hb == null || hb.polygon == null) continue;
            // position polygon if it has offset
            TransformComponent zt = mTrans.get(z);
            if (zt != null) hb.polygon.setPosition(zt.position.x + hb.offsetX, zt.position.y + hb.offsetY);
            if (hb.polygon.contains(px, py)) {
                found = z;
                break;
            }
        }

        if (found != currentZone) {
            // exited previous
            if (currentZone != null) {
                if (mCity.has(currentZone)) cityWindow.closeWithAnimation();
                if (mForest.has(currentZone)) forestWindow.closeWithAnimation();
                if (mQuarry.has(currentZone)) quarryWindow.closeWithAnimation();
            }
            currentZone = found;
            // entered new
            if (currentZone != null) {
                if (mCity.has(currentZone)) {
                    CityComponent cc = mCity.get(currentZone);
                    cityWindow.open(currentZone, mTrans.get(currentZone), cc);
                } else if (mForest.has(currentZone)) {
                    ForestComponent fc = mForest.get(currentZone);
                    forestWindow.open(currentZone, mTrans.get(currentZone), fc);
                } else if (mQuarry.has(currentZone)) {
                    QuarryComponent qc = mQuarry.get(currentZone);
                    quarryWindow.open(currentZone, mTrans.get(currentZone), qc);
                }
            }
        }
    }
}
