package ru.socol.learning.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.Input;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.ForestComponent;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.InventoryComponent;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;

/**
 * Window system for forest interactions.
 * Uses a shared Stage (provided externally) so multiple windows can be shown
 * without adding/removing separate input processors.
 */
public class ForestWindowSystem extends EntitySystem {
    private final Stage stage; // shared stage provided by UI system
    private final Skin skin;
    private Window window;
    private Label nameLabel;
    private TextButton closeButton;
    private TextButton cutButton;
    private boolean open = false;
    private Entity currentForest;
    private ForestComponent currentForestComp;
    private Engine engine;

    private ImmutableArray<Entity> players;
    private ComponentMapper<PlayerComponent> mPlayer = ComponentMapper.getFor(PlayerComponent.class);
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);

    public ForestWindowSystem(Stage sharedStage) {
        this.stage = sharedStage;
        this.skin = ru.socol.learning.Assets.i().getSkinOrFallback();
    }

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
    }

    public boolean isWindowOpen() { return open; }

    public void open(Entity forest, TransformComponent t, ForestComponent fc) {
        if (open) return;
        currentForest = forest;
        currentForestComp = fc;

        window = new Window(fc.name != null ? fc.name : "Forest", skin);
        window.pad(10);
        window.setModal(true);
        window.setMovable(true);
        window.defaults().pad(6);

        nameLabel = new Label(fc.name != null ? fc.name : "Forest", skin);
        window.add(nameLabel).colspan(2).row();

        Table right = new Table(skin);

        cutButton = new TextButton("Start Cutting", skin);
        cutButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleCutting();
            }
        });
        right.add(cutButton).fillX().row();

        closeButton = new TextButton("Close", skin);
        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                closeWithAnimation();
            }
        });
        right.add(closeButton).fillX().row();

        window.add(right).row();

        window.pack();
        window.setPosition((stage.getViewport().getScreenWidth() - window.getWidth()) / 2f,
                (stage.getViewport().getScreenHeight() - window.getHeight()) / 2f);

        window.getColor().a = 0f;
        window.setScale(0.92f);
        window.addAction(
            Actions.sequence(
                Actions.parallel(
                    Actions.fadeIn(0.24f, Interpolation.fade),
                    Actions.scaleTo(1f, 1f, 0.24f, Interpolation.swingOut)
                )
            )
        );

        stage.addActor(window);
        open = true;

        // ensure players reference is fresh
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
        updateCutButton();
    }

    private void toggleCutting() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        inv.cutting = !inv.cutting;
        updateCutButton();
    }

    private void updateCutButton() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        cutButton.setText(inv.cutting ? "Stop Cutting" : "Start Cutting");
    }

    public void closeWithAnimation() {
        if (!open || window == null) return;
        window.addAction(
            Actions.sequence(
                Actions.parallel(
                    Actions.fadeOut(0.18f, Interpolation.fade),
                    Actions.scaleTo(0.95f, 0.95f, 0.18f, Interpolation.pow2)
                ),
                Actions.run(new Runnable() {
                    @Override
                    public void run() {
                        actuallyClose();
                    }
                })
            )
        );
    }

    public void close() {
        if (!open) return;
        actuallyClose();
    }

    private void actuallyClose() {
        if (window != null) window.remove();
        window = null;
        nameLabel = null;
        cutButton = null;
        closeButton = null;
        currentForest = null;
        currentForestComp = null;
        open = false;
        // ensure cutting stopped when leaving forest
        if (players != null && players.size() > 0) {
            Entity p = players.first();
            InventoryComponent inv = mInv.get(p);
            if (inv != null) inv.cutting = false;
        }
    }

    @Override
    public void update(float delta) {
        if (open && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            closeWithAnimation();
        }

        if (open && Gdx.input.justTouched()) {
            Vector2 stageCoords = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            stage.screenToStageCoordinates(stageCoords);
            Actor hit = stage.hit(stageCoords.x, stageCoords.y, true);
            if (hit == null || !isDescendantOfWindow(hit)) {
                closeWithAnimation();
            }
        }

        // update button label if needed
        if (open) updateCutButton();

        stage.act(delta);
        stage.draw();
    }

    private boolean isDescendantOfWindow(Actor a) {
        if (window == null || a == null) return false;
        Actor cur = a;
        while (cur != null) {
            if (cur == window) return true;
            cur = cur.getParent();
        }
        return false;
    }

    @Override
    public void removedFromEngine(com.badlogic.ashley.core.Engine engine) {
        // Don't dispose shared stage here; it is owned by UI system (CityWindowSystem)
    }
}
