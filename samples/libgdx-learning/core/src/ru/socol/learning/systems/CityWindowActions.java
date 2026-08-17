package ru.socol.learning.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.Gdx;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.InventoryComponent;

/**
 * Small system providing actions for CityWindowSystem: selling wood and buying improved axe.
 */
public class CityWindowActions extends EntitySystem {
    private ImmutableArray<Entity> players;
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);

    @Override
    public void addedToEngine(Engine engine) {
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
    }

    public void sellAllWood() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        int sold = inv.wood;
        inv.coins += sold; // 1 coin per wood
        inv.wood = 0;
        Gdx.app.log("CityWindowActions", "Sold wood x" + sold + " -> coins=" + inv.coins);
    }

    public boolean buyAxe(int cost) {
        if (players == null || players.size() == 0) return false;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return false;
        if (inv.coins >= cost && inv.axeLevel < 2) {
            inv.coins -= cost;
            inv.axeLevel = 2;
            Gdx.app.log("CityWindowActions", "Bought improved axe. coins=" + inv.coins);
            return true;
        }
        return false;
    }
}
