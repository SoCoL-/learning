package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Marker component for quarry interactive object.
 */
public class QuarryComponent implements Component {
    public String name;

    public QuarryComponent() {}
    public QuarryComponent(String name) { this.name = name; }
}
