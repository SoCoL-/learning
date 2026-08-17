package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.graphics.Texture;

public class CityComponent implements Component {
    public String name;
    public Texture miniMap;
    public int population;
    public java.util.Map<String, Integer> resources;

    public CityComponent() {}

    public CityComponent(String name, Texture miniMap, int population, java.util.Map<String,Integer> resources) {
        this.name = name;
        this.miniMap = miniMap;
        this.population = population;
        this.resources = resources;
    }
}
