package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.Gdx;
import ru.socol.learning.components.InventoryComponent;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.TransformComponent;

/**
 * HarvestSystem: gives player wood periodically while cutting in forest.
 */
public class HarvestSystem extends EntitySystem {
    private ImmutableArray<Entity> players;
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);
    private ComponentMapper<TransformComponent> mTrans = ComponentMapper.getFor(TransformComponent.class);

    // accumulate time while cutting
    private float accumulator = 0f;

    @Override
    public void addedToEngine(Engine engine) {
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class, TransformComponent.class).get());
    }

    @Override
    public void update(float delta) {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;

        if (!inv.cutting) {
            accumulator = 0f;
            return;
        }

        accumulator += delta;
        // grant 1*axeLevel wood per second
        while (accumulator >= 1f) {
            accumulator -= 1f;
            int gained = inv.axeLevel; // basic 1, improved 2
            inv.wood += gained;
            Gdx.app.log("HarvestSystem", "Gained wood x" + gained + " -> total=" + inv.wood);
        }
    }
}
