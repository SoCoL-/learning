package ru.socol.learning.ui;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;

public class LoadingScreen implements Screen {
    private final AssetManager manager;
    private final Runnable onLoaded;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private boolean finishedNotified = false;

    public LoadingScreen(AssetManager manager, Runnable onLoaded) {
        this.manager = manager;
        this.onLoaded = onLoaded;
        this.batch = new SpriteBatch();
        this.font = new BitmapFont();
    }

    @Override
    public void render(float delta) {
        boolean done = manager.update();
        float progress = manager.getProgress();
        draw((int) (progress * 100f));

        if (done && !finishedNotified) {
            finishedNotified = true;
            if (onLoaded != null) onLoaded.run();
        }
    }

    private void draw(int percent) {
        Gdx.gl.glClearColor(0.1f, 0.12f, 0.14f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        batch.begin();
        font.draw(batch, "Loading: " + percent + "%", 20, 40);
        font.draw(batch, "[" + "=".repeat(Math.max(0, (int)(percent/5))) + "]", 20, 20);
        batch.end();
    }

    @Override public void resize(int width, int height) {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
