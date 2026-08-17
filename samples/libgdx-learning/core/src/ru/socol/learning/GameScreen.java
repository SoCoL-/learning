package ru.socol.learning;

import com.badlogic.ashley.core.Engine;
import com.badlogic.ashley.core.Entity;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.assets.loaders.resolvers.InternalFileHandleResolver;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import ru.socol.learning.components.TransformComponent;
import ru.socol.learning.components.TextureComponent;
import ru.socol.learning.components.CityComponent;
import ru.socol.learning.components.HoverComponent;
import ru.socol.learning.components.HitboxComponent;
import ru.socol.learning.components.PlayerComponent;
import ru.socol.learning.systems.RenderingSystem;
import ru.socol.learning.systems.CameraSystem;
import ru.socol.learning.systems.HoverSystem;
import ru.socol.learning.systems.CityWindowSystem;
import ru.socol.learning.systems.CityClickSystem;
import ru.socol.learning.systems.CameraInputProcessor;
import ru.socol.learning.systems.PlayerSystem;
import ru.socol.learning.systems.PlayerInputProcessor;
import ru.socol.learning.systems.HUDSystem;
import ru.socol.learning.loaders.CityDataLoader;
import ru.socol.learning.model.CityData;
import ru.socol.learning.ui.LoadingScreen;
import com.badlogic.gdx.math.Polygon;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Pixmap.Format;

/**
 * GameScreen с двухэтапной загрузкой:
 */
public class GameScreen extends ScreenAdapter {
    private final Engine engine;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final AssetManager manager;

    private final int tileW = 256;
    private final int tileH = 256;
    private final int cols = 6;
    private final int rows = 4;
    private final int mapWidth = cols * tileW;
    private final int mapHeight = rows * tileH;

    private enum Phase { LOAD_JSON, LOAD_ASSETS, RUNNING }
    private Phase phase = Phase.LOAD_JSON;

    private CityData[] cityDatas;
    private LoadingScreen loadingScreen;
    private CameraSystem cameraSystem;
    private PlayerSystem playerSystem;

    public GameScreen() {
        Assets.i().initManager();
        manager = Assets.i().getManager();

        // register loader for CityData[]
        manager.setLoader(CityData[].class, new CityDataLoader(new InternalFileHandleResolver()));

        // load cities.json (async)
        manager.load("cities.json", CityData[].class);

        loadingScreen = new LoadingScreen(manager, null);

        // engine and systems
        engine = new Engine();
        batch = new SpriteBatch();
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 800, 600);

        cameraSystem = new CameraSystem(camera, mapWidth, mapHeight, 400);
        engine.addSystem(cameraSystem);
        engine.addSystem(new HoverSystem(camera));
        engine.addSystem(new RenderingSystem(batch, camera));

        // create map tiles
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                Texture t = createTileTexture(x, y, tileW, tileH);
                Entity e = new Entity();
                TransformComponent tc = new TransformComponent();
                tc.position.set(x * tileW, y * tileH);
                tc.width = tileW;
                tc.height = tileH;
                e.add(tc);
                TextureComponent texc = new TextureComponent();
                texc.region = t;
                e.add(texc);
                engine.addEntity(e);
            }
        }

        // create player entity with transform
        Entity player = new Entity();
        PlayerComponent pc = new PlayerComponent("Player");
        TransformComponent pt = new TransformComponent();
        // place player in center of map
        pt.position.set(mapWidth * 0.5f, mapHeight * 0.5f);
        pt.width = 16; pt.height = 16;
        player.add(pc);
        player.add(pt);
        engine.addEntity(player);
    }

    @Override
    public void render(float delta) {
        switch (phase) {
            case LOAD_JSON:
                if (manager.update()) {
                    cityDatas = manager.get("cities.json", CityData[].class);
                    if (cityDatas == null) cityDatas = new CityData[0];

                    for (CityData cd : cityDatas) {
                        if (cd.texture != null && !cd.texture.isEmpty()) manager.load(cd.texture, Texture.class);
                        if (cd.mini != null && !cd.mini.isEmpty()) manager.load(cd.mini, Texture.class);
                    }
                    manager.load("uiskin.json", com.badlogic.gdx.scenes.scene2d.ui.Skin.class);

                    loadingScreen = new LoadingScreen(manager, null);
                    phase = Phase.LOAD_ASSETS;
                } else {
                    loadingScreen.render(delta);
                }
                break;

            case LOAD_ASSETS:
                if (manager.update()) {
                    CityWindowSystem uiSystem = new CityWindowSystem();
                    engine.addSystem(uiSystem);
                    engine.addSystem(new CityClickSystem(camera, uiSystem));
                    cameraSystem.setUiSystem(uiSystem);

                    // player system (draws player and handles movement)
                    playerSystem = new PlayerSystem(camera, 220f, batch);
                    engine.addSystem(playerSystem);

                    // HUD system
                    HUDSystem hud = new HUDSystem();
                    engine.addSystem(hud);

                    Stage stage = uiSystem.getStage();
                    // Input: HUD stage first (for HUD input), then UI stage, then camera drag, then player input
                    CameraInputProcessor cameraInput = new CameraInputProcessor(cameraSystem, camera);
                    PlayerInputProcessor playerInput = new PlayerInputProcessor(playerSystem, camera);
                    InputMultiplexer im = new InputMultiplexer();
                    im.addProcessor(hud.getStage());
                    im.addProcessor(stage);
                    im.addProcessor(cameraInput);
                    im.addProcessor(playerInput);
                    Gdx.input.setInputProcessor(im);

                    for (CityData cd : cityDatas) {
                        createCityFromData(cd);
                    }

                    phase = Phase.RUNNING;
                } else {
                    loadingScreen.render(delta);
                }
                break;

            case RUNNING:
                engine.update(delta);
                break;
        }
    }

    private void createCityFromData(CityData cd) {
        int w = 48, h = 48;
        Texture cityTex = null;
        Texture mini = null;
        if (cd.texture != null && !cd.texture.isEmpty() && manager.isLoaded(cd.texture, Texture.class)) {
            cityTex = manager.get(cd.texture, Texture.class);
        } else {
            cityTex = Assets.i().getTexture(cd.texture, w, h);
        }
        if (cd.mini != null && !cd.mini.isEmpty() && manager.isLoaded(cd.mini, Texture.class)) {
            mini = manager.get(cd.mini, Texture.class);
        } else {
            mini = Assets.i().getTexture(cd.mini, 160, 160);
        }

        Entity city = new Entity();
        TransformComponent ct = new TransformComponent();
        ct.position.set(cd.x, cd.y);
        ct.width = w;
        ct.height = h;
        city.add(ct);

        TextureComponent ctex = new TextureComponent();
        ctex.region = cityTex;
        city.add(ctex);

        city.add(new HoverComponent());

        CityComponent cc = new CityComponent(cd.name, mini, cd.population, cd.resources);
        city.add(cc);

        float[] verts = cd.hitbox;
        if (verts == null || verts.length < 6) {
            verts = new float[]{0f,0f,w,0f,w,h,0f,h};
        }
        Polygon poly = new Polygon(verts);
        HitboxComponent hb = new HitboxComponent(poly);
        city.add(hb);

        engine.addEntity(city);
    }

    private Texture createTileTexture(int col, int row, int w, int h) {
        Pixmap pm = new Pixmap(w, h, Format.RGBA8888);
        float r = (col % 3) * 0.25f + 0.3f;
        float g = (row % 3) * 0.25f + 0.3f;
        float b = ((col + row) % 2) * 0.15f + 0.4f;
        pm.setColor(r, g, b, 1f);
        pm.fillRectangle(0, 0, w, h);
        pm.setColor(0f, 0f, 0f, 0.12f);
        for (int i = 0; i < 6; i++) pm.drawRectangle(i * 40, i * 40, Math.max(2, w - i * 40), Math.max(2, h - i * 40));
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    @Override
    public void dispose() {
        batch.dispose();
        RenderingSystem rs = engine.getSystem(RenderingSystem.class);
        if (rs != null) rs.dispose();
    }
}
