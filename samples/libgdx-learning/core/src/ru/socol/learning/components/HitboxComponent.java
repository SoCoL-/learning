package ru.socol.learning.components;

import com.badlogic.ashley.core.Component;
import com.badlogic.gdx.math.Polygon;

public class HitboxComponent implements Component {
    public final Polygon polygon;
    public float offsetX = 0f;
    public float offsetY = 0f;

    public HitboxComponent(Polygon polygon) {
        this.polygon = polygon;
    }
}
