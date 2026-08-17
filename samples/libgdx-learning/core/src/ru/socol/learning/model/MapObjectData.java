package ru.socol.learning.model;

/**
 * Map object JSON model. Supports forest, quarry, city etc.
 */
public class MapObjectData {
    public String type; // e.g., "forest", "quarry", "city"
    public String name;
    public float x;
    public float y;
    public int width = 48;
    public int height = 48;
    public String texture;
    public float[] hitbox;

    public MapObjectData() {}
}
