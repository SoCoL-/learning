package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Inventory component for player: wood, coins, stone and tool levels. Also flags for actions.
 */
public class InventoryComponent implements Component {
    public int wood = 0;
    public int coins = 0;
    public int stone = 0; // new resource: stone from quarry
    public int axeLevel = 1; // 1 = basic axe, 2 = improved
    public int pickaxeLevel = 1; // 1 = basic pickaxe, can be upgraded later
    public boolean cutting = false; // whether player is currently cutting
    public boolean mining = false; // whether player is currently mining

    public InventoryComponent() {}
}
