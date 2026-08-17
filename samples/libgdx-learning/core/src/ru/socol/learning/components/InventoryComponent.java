package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Inventory component for player: wood, coins and axe level. Also flags for actions.
 */
public class InventoryComponent implements Component {
    public int wood = 0;
    public int coins = 0;
    public int axeLevel = 1; // 1 = basic axe, 2 = improved
    public boolean cutting = false; // whether player is currently cutting

    public InventoryComponent() {}
}
