package ru.socol.learning.systems;

import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import ru.socol.learning.components.InventoryComponent;
import ru.socol.learning.components.PlayerComponent;

/**
 * PersistenceSystem: saves/loads player inventory using LibGDX Preferences.
 * - Autosaves periodically
 * - Saves on explicit save() call
 */
public class PersistenceSystem extends EntitySystem {
    private static final String PREF_NAME = "socol_learning_save";
    private static final String KEY_WOOD = "player.wood";
    private static final String KEY_COINS = "player.coins";
    private static final String KEY_AXE = "player.axe";
    private static final String KEY_STONE = "player.stone";
    private static final String KEY_PICKAXE = "player.pickaxe";

    private ImmutableArray<Entity> players;
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);

    private final Preferences prefs;
    private float autosaveAccumulator = 0f;
    private final float autosaveInterval = 5f; // seconds

    public PersistenceSystem() {
        prefs = Gdx.app.getPreferences(PREF_NAME);
    }

    @Override
    public void addedToEngine(Engine engine) {
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
        // try to load saved inventory and apply to first player
        if (players != null && players.size() > 0) {
            Entity p = players.first();
            InventoryComponent inv = mInv.get(p);
            if (inv != null) {
                loadInto(inv);
            }
        }
    }

    @Override
    public void update(float delta) {
        autosaveAccumulator += delta;
        if (autosaveAccumulator >= autosaveInterval) {
            autosaveAccumulator = 0f;
            save();
        }
    }

    public void save() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        prefs.putInteger(KEY_WOOD, inv.wood);
        prefs.putInteger(KEY_COINS, inv.coins);
        prefs.putInteger(KEY_AXE, inv.axeLevel);
        prefs.putInteger(KEY_STONE, inv.stone);
        prefs.putInteger(KEY_PICKAXE, inv.pickaxeLevel);
        prefs.flush();
        Gdx.app.log("Persistence", "Saved inventory: wood=" + inv.wood + " coins=" + inv.coins + " stone=" + inv.stone + " axe=" + inv.axeLevel + " pickaxe=" + inv.pickaxeLevel);
    }

    private void loadInto(InventoryComponent inv) {
        if (inv == null) return;
        if (prefs.contains(KEY_WOOD)) inv.wood = prefs.getInteger(KEY_WOOD, inv.wood);
        if (prefs.contains(KEY_COINS)) inv.coins = prefs.getInteger(KEY_COINS, inv.coins);
        if (prefs.contains(KEY_AXE)) inv.axeLevel = prefs.getInteger(KEY_AXE, inv.axeLevel);
        if (prefs.contains(KEY_STONE)) inv.stone = prefs.getInteger(KEY_STONE, inv.stone);
        if (prefs.contains(KEY_PICKAXE)) inv.pickaxeLevel = prefs.getInteger(KEY_PICKAXE, inv.pickaxeLevel);
        Gdx.app.log("Persistence", "Loaded inventory: wood=" + inv.wood + " coins=" + inv.coins + " stone=" + inv.stone + " axe=" + inv.axeLevel + " pickaxe=" + inv.pickaxeLevel);
    }
}
