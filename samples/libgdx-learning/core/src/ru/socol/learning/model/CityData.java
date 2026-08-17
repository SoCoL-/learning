package ru.socol.learning.model;

import java.util.HashMap;

/**
 * City JSON model.
 */
public class CityData {
    public String name;
    public float x;
    public float y;
    public int population = 0;
    public java.util.HashMap<String, Integer> resources;
    public String texture;
    public String mini;
    public float[] hitbox;

    // public no-arg constructor required by libGDX Json
    public CityData() {}
}
