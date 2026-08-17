package ru.socol.learning.systems;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.Gdx;
import ru.socol.learning.Assets;
import ru.socol.learning.components.PlayerComponent;

/**
 * HUD system: draws a simple HUD with player's name.
 */
public class HUDSystem extends EntitySystem {
    private Stage stage;
    private Label nameLabel;
    private Skin skin;

    private ImmutableArray<Entity> players;
    private ComponentMapper<PlayerComponent> mPlayer = ComponentMapper.getFor(PlayerComponent.class);

    public HUDSystem() {
        skin = Assets.i().getSkinOrFallback();
        stage = new Stage(new ScreenViewport());
        nameLabel = new Label("Player: ", skin);
        nameLabel.setAlignment(Align.left);
        nameLabel.setPosition(10, stage.getViewport().getScreenHeight() - 24);
        stage.addActor(nameLabel);
    }

    @Override
    public void addedToEngine(Engine engine) {
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class).get());
    }

    public Stage getStage() { return stage; }

    @Override
    public void update(float delta) {
        if (players != null && players.size() > 0) {
            Entity p = players.first();
            PlayerComponent pc = mPlayer.get(p);
            String nm = pc != null && pc.name != null ? pc.name : "";
            nameLabel.setText("Player: " + nm);
        }
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void removedFromEngine(Engine engine) {
        stage.dispose();
    }
}
