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
import ru.socol.learning.components.QuarryComponent;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.components.InventoryComponent;
import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Family;
import com.badlogic.ashley.utils.ImmutableArray;
import com.badlogic.ashley.core.ComponentMapper;

/**
 * QuarryWindowSystem: window for quarry interactions (start/stop mining).
 */
public class QuarryWindowSystem extends EntitySystem {
    private final UIManager ui;
    private final Skin skin;
    private Window window;
    private Label nameLabel;
    private TextButton closeButton;
    private TextButton mineButton;
    private boolean open = false;
    private Entity currentQuarry;
    private QuarryComponent currentQuarryComp;
    private Engine engine;

    private ImmutableArray<Entity> players;
    private ComponentMapper<PlayerComponent> mPlayer = ComponentMapper.getFor(PlayerComponent.class);
    private ComponentMapper<InventoryComponent> mInv = ComponentMapper.getFor(InventoryComponent.class);

    public QuarryWindowSystem(UIManager uiManager) {
        this.ui = uiManager;
        this.skin = ui.getSkin();
    }

    @Override
    public void addedToEngine(Engine engine) {
        this.engine = engine;
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
    }

    public boolean isWindowOpen() { return open; }

    public void open(Entity quarry, TransformComponent t, QuarryComponent qc) {
        if (open) return;
        currentQuarry = quarry;
        currentQuarryComp = qc;

        window = new Window(qc.name != null ? qc.name : "Quarry", skin);
        window.pad(10);
        window.setModal(true);
        window.setMovable(true);
        window.defaults().pad(6);

        nameLabel = new Label(qc.name != null ? qc.name : "Quarry", skin);
        window.add(nameLabel).colspan(2).row();

        Table right = new Table(skin);

        mineButton = new TextButton("Start Mining", skin);
        mineButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                toggleMining();
            }
        });
        right.add(mineButton).fillX().row();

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
        window.setPosition((ui.getStage().getViewport().getScreenWidth() - window.getWidth()) / 2f,
                (ui.getStage().getViewport().getScreenHeight() - window.getHeight()) / 2f);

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

        ui.showWindow(window);
        open = true;

        // ensure players reference is fresh
        players = engine.getEntitiesFor(Family.all(PlayerComponent.class, InventoryComponent.class).get());
        updateMineButton();
    }

    private void toggleMining() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        inv.mining = !inv.mining;
        updateMineButton();
    }

    private void updateMineButton() {
        if (players == null || players.size() == 0) return;
        Entity p = players.first();
        InventoryComponent inv = mInv.get(p);
        if (inv == null) return;
        mineButton.setText(inv.mining ? "Stop Mining" : "Start Mining");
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
        if (window != null) ui.closeWindow(window);
        window = null;
        nameLabel = null;
        mineButton = null;
        closeButton = null;
        currentQuarry = null;
        currentQuarryComp = null;
        open = false;
        // ensure mining stopped
        if (players != null && players.size() > 0) {
            Entity p = players.first();
            InventoryComponent inv = mInv.get(p);
            if (inv != null) inv.mining = false;
        }
    }

    @Override
    public void update(float delta) {
        if (open && Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            closeWithAnimation();
        }

        Stage stage = ui.getStage();
        if (open && Gdx.input.justTouched()) {
            Vector2 stageCoords = new Vector2(Gdx.input.getX(), Gdx.input.getY());
            stage.screenToStageCoordinates(stageCoords);
            Actor hit = stage.hit(stageCoords.x, stageCoords.y, true);
            if (hit == null || !isDescendantOfWindow(hit)) {
                closeWithAnimation();
            }
        }

        if (open) updateMineButton();

        ui.act(delta);
        ui.draw();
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
        // Don't dispose shared stage here; it is owned by UIManager
    }
}
