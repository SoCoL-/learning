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
 * QuarryHarvestSystem: gives player stone periodically while mining in quarry.
 */
public class QuarryHarvestSystem extends EntitySystem {
    private ImmutableArray<Entity> players;
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);
    private ComponentMapper<TransformComponent> mTrans = ComponentMapper.getFor(TransformComponent.class);

    // accumulate time while mining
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

        if (!inv.mining) {
            accumulator = 0f;
            return;
        }

        accumulator += delta;
        // grant 1*pickaxeLevel stone per second
        while (accumulator >= 1f) {
            accumulator -= 1f;
            int gained = inv.pickaxeLevel; // basic 1, improved etc
            inv.stone += gained;
            Gdx.app.log("QuarryHarvestSystem", "Gained stone x" + gained + " -> total=" + inv.stone);
        }
    }
}
