package ru.socol.learning;

import com.badlogic.gdx.backends.lwjgl.LwjglApplication;
import com.badlogic.gdx.backends.lwjgl.LwjglApplicationConfiguration;

public class DesktopLauncher {
    public static void main (String[] arg) {
        LwjglApplicationConfiguration config = new LwjglApplicationConfiguration();
        config.title = "LibGDX-Ashley-Demo";
        config.width = 800;
        config.height = 600;
        new LwjglApplication(new MyGame(), config);
    }
}
