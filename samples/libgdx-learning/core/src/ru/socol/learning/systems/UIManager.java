package ru.socol.learning.systems;

import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/**
 * UIManager: centralized owner of shared UI Stage, dim overlay and simple window stack management.
 */
public class UIManager {
    private final Stage stage;
    private final Skin skin;
    private final Image dim;
    private int modalCount = 0;

    public UIManager() {
        stage = new Stage(new com.badlogic.gdx.utils.viewport.ScreenViewport());
        skin = ru.socol.learning.Assets.i().getSkinOrFallback();

        // create 1x1 black texture for dim
        Pixmap pm = new Pixmap(1, 1, Format.RGBA8888);
        pm.setColor(0f, 0f, 0f, 1f);
        pm.fill();
        Texture t = new Texture(pm);
        pm.dispose();

        dim = new Image(new TextureRegionDrawable(new TextureRegion(t)));
        dim.setColor(0f, 0f, 0f, 0.45f);
        dim.setSize(stage.getViewport().getWorldWidth(), stage.getViewport().getWorldHeight());
        dim.setFillParent(true);
        // consume clicks on dim so clicks do not fall through to the world
        dim.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                // consume
            }
        });
    }

    public Stage getStage() {
        return stage;
    }

    public Skin getSkin() { return skin; }

    /**
     * Show a window on the shared stage. If window is modal, show dim background.
     */
    public void showWindow(final Window w) {
        if (w == null) return;
        if (w.isModal()) {
            modalCount++;
            if (!dim.hasParent()) {
                stage.addActor(dim);
            }
        }
        stage.addActor(w);
        w.toFront();
        stage.setKeyboardFocus(w);
    }

    /**
     * Close a window previously added via showWindow.
     */
    public void closeWindow(final Window w) {
        if (w == null) return;
        w.remove();
        if (w.isModal()) {
            modalCount = Math.max(0, modalCount - 1);
            if (modalCount == 0 && dim.hasParent()) {
                dim.remove();
            }
        }
    }

    public void act(float delta) {
        stage.act(delta);
    }

    public void draw() {
        stage.draw();
    }

    public void dispose() {
        // dispose the stage; texture used by dim will be disposed by stage when it disposes its batch texture cache
        stage.dispose();
    }
}
