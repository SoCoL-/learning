package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Marker component for forest interactive object.
 */
public class ForestComponent implements Component {
    public String name;

    public ForestComponent() {}
    public ForestComponent(String name) { this.name = name; }
}
