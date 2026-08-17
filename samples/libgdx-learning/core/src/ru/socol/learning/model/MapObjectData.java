package ru.socol.learning.model;

/**
 * Map object JSON model. Supports forest, quarry, city, zone etc.
 */
public class MapObjectData {
    public String type; // e.g., "forest", "quarry", "city", "zone"
    public String name;
    public float x;
    public float y;
    public int width = 48;
    public int height = 48;
    public String texture;
    public float[] hitbox;
    public String terrain; // optional: "road", "meadow", "forest", "mountain"

    public MapObjectData() {}
}
