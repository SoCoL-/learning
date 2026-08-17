package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;

/**
 * Компонент игрока — хранит имя.
 */
public class PlayerComponent implements Component {
    public String name;

    public PlayerComponent() {}

    public PlayerComponent(String name) {
        this.name = name;
    }
}
