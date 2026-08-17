package ru.socol.learning.systems;

import com.badlogic.ashley.core.Entity;
import com.badlogic.ashley.core.EntitySystem;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Window;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.CityComponent;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.math.Interpolation;

import java.util.Map;

import ru.socol.learning.systems.CityWindowActions;

public class CityWindowSystem extends EntitySystem {
    private final Stage stage;
    private final Skin skin;
    private Window window;
    private Label nameLabel;
    private Image mapImage;
    private TextButton closeButton;
    private TextButton taxButton;
    private TextButton buildButton;
    private TextButton sellButton;
    private TextButton buyAxeButton;
    private Label populationLabel;
    private Table resourcesTable;
    private boolean open = false;
    private Entity currentCity;
    private CityComponent currentCityComp;

    private final CityWindowActions actions;

    public CityWindowSystem(CityWindowActions actions) {
        stage = new Stage(new ScreenViewport());
        skin = ru.socol.learning.Assets.i().getSkinOrFallback();
        this.actions = actions;
    }

    public Stage getStage() { return stage; }
    public boolean isWindowOpen() { return open; }

    public void open(Entity city, TransformComponent t, CityComponent cc) {
        if (open) return;
        currentCity = city;
        currentCityComp = cc;

        window = new Window(cc.name != null ? cc.name : "City", skin);
        window.pad(10);
        window.setModal(true);
        window.setMovable(true);
        window.defaults().pad(6);

        nameLabel = new Label(cc.name != null ? cc.name : "Unnamed", skin);
        window.add(nameLabel).colspan(2).row();

        if (cc.miniMap != null) {
            mapImage = new Image(new TextureRegionDrawable(new TextureRegion(cc.miniMap)));
            window.add(mapImage).size(160, 160);
        } else {
            window.add(new Label("No map", skin)).size(160, 160);
        }

        Table right = new Table(skin);
        populationLabel = new Label("Population: " + cc.population, skin);
        right.add(populationLabel).row();

        resourcesTable = new Table(skin);
        updateResourcesTable(cc);
        right.add(resourcesTable).row();

        taxButton = new TextButton("Collect Taxes", skin);
        taxButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                collectTaxes();
            }
        });

        buildButton = new TextButton("Build House (+10 pop)", skin);
        buildButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                buildHouse();
            }
        });

        sellButton = new TextButton("Sell Wood (all)", skin);
        sellButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (actions != null) actions.sellAllWood();
            }
        });

        buyAxeButton = new TextButton("Buy Improved Axe (5)", skin);
        buyAxeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (actions != null) {
                    boolean ok = actions.buyAxe(5);
                    if (ok) buyAxeButton.setText("Axe Bought");
                }
            }
        });

        right.add(taxButton).fillX().row();
        right.add(buildButton).fillX().row();
        right.add(sellButton).fillX().row();
        right.add(buyAxeButton).fillX().row();

        window.add(right).row();

        closeButton = new TextButton("Close", skin);
        closeButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                closeWithAnimation();
            }
        });
        window.add(closeButton).colspan(2).row();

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
    }

    private void updateResourcesTable(CityComponent cc) {
        resourcesTable.clear();
        if (cc.resources != null && !cc.resources.isEmpty()) {
            for (Map.Entry<String, Integer> e : cc.resources.entrySet()) {
                resourcesTable.add(new Label(e.getKey() + ": " + e.getValue(), skin)).left().row();
            }
        } else {
            resourcesTable.add(new Label("No resources", skin)).left().row();
        }
    }

    private void collectTaxes() {
        if (currentCityComp == null) return;
        if (currentCityComp.resources == null) currentCityComp.resources = new java.util.HashMap<>();
        Integer gold = currentCityComp.resources.get("gold");
        if (gold == null) gold = 0;
        gold += 10;
        currentCityComp.resources.put("gold", gold);
        updateResourcesTable(currentCityComp);
    }

    private void buildHouse() {
        if (currentCityComp == null) return;
        currentCityComp.population += 10;
        populationLabel.setText("Population: " + currentCityComp.population);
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
        mapImage = null;
        closeButton = null;
        taxButton = null;
        buildButton = null;
        sellButton = null;
        buyAxeButton = null;
        populationLabel = null;
        resourcesTable = null;
        currentCity = null;
        currentCityComp = null;
        open = false;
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
        stage.dispose();
    }
}
