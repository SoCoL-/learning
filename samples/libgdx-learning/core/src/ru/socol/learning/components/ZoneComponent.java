package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Zone component marks an area with terrain type and movement speed modifier.
 */
public class ZoneComponent implements Component {
    public String terrain = "meadow";
    public float speedMultiplier = 1.0f;

    public ZoneComponent() {}
    public ZoneComponent(String terrain, float speedMultiplier) { this.terrain = terrain; this.speedMultiplier = speedMultiplier; }
}
