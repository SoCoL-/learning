package ru.socol.learning;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

/**
 * Wrapper around AssetManager with fallback texture generation.
 */
public class Assets {
    private static Assets inst;
    private AssetManager manager;
    private Skin fallbackSkin;

    private Assets() {}

    public static Assets i() {
        if (inst == null) inst = new Assets();
        return inst;
    }

    public void initManager() {
        if (manager == null) manager = new AssetManager();
    }

    public AssetManager getManager() { return manager; }

    public void queueTexture(String path) {
        if (path == null || path.isEmpty()) return;
        if (manager == null) return;
        FileHandle fh = Gdx.files.internal(path);
        if (fh.exists()) manager.load(path, Texture.class);
        else Gdx.app.log("Assets", "Texture not found: " + path);
    }

    public void queueSkin(String skinJsonPath) {
        if (skinJsonPath == null || skinJsonPath.isEmpty()) return;
        if (manager == null) return;
        FileHandle fh = Gdx.files.internal(skinJsonPath);
        if (fh.exists()) manager.load(skinJsonPath, Skin.class);
        else Gdx.app.log("Assets", "Skin not found: " + skinJsonPath);
    }

    public void finishLoading() { if (manager != null) manager.finishLoading(); }
    public boolean update() { if (manager == null) return true; return manager.update(); }
    public boolean isFinished() { if (manager == null) return true; return manager.update(0f); }

    public Texture getTexture(String path, int fallbackW, int fallbackH) {
        if (path != null && manager != null && manager.isLoaded(path, Texture.class)) {
            return manager.get(path, Texture.class);
        } else {
            return createFallbackTexture(fallbackW, fallbackH, path);
        }
    }

    public Skin getSkinOrFallback() {
        if (manager != null && manager.isLoaded("uiskin.json")) {
            return manager.get("uiskin.json", Skin.class);
        } else {
            if (fallbackSkin == null) fallbackSkin = createFallbackSkin();
            return fallbackSkin;
        }
    }

    public void dispose() {
        if (manager != null) {
            manager.clear();
            manager.dispose();
            manager = null;
        }
        if (fallbackSkin != null) {
            BitmapFont f = fallbackSkin.getFont("default-font");
            if (f != null) f.dispose();
            fallbackSkin.dispose();
            fallbackSkin = null;
        }
    }

    private Texture createFallbackTexture(int w, int h, String tag) {
        Pixmap pm = new Pixmap(Math.max(4, w), Math.max(4, h), Pixmap.Format.RGBA8888);
        int code = tag != null ? Math.abs(tag.hashCode()) : 0xabcdef;
        float r = ((code >> 16) & 0xFF) / 255f;
        float g = ((code >> 8) & 0xFF) / 255f;
        float b = (code & 0xFF) / 255f;
        pm.setColor(Math.max(0.2f, r), Math.max(0.2f, g), Math.max(0.2f, b), 1f);
        pm.fill();
        pm.setColor(0f,0f,0f,0.6f);
        pm.drawRectangle(0,0,w-1,h-1);
        Texture t = new Texture(pm);
        pm.dispose();
        return t;
    }

    private Skin createFallbackSkin() {
        Skin s = new Skin();
        BitmapFont font = new BitmapFont();
        s.add("default-font", font);

        Pixmap pm = new Pixmap(8,8, Pixmap.Format.RGBA8888);
        pm.setColor(0.2f,0.2f,0.2f,1f);
        pm.fill();
        Texture tex = new Texture(pm);
        pm.dispose();

        s.add("background", new TextureRegionDrawable(new TextureRegion(tex)));

        com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle ls = new com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle();
        ls.font = font;
        ls.fontColor = Color.WHITE;
        s.add("default", ls);

        com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle tbs = new com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle();
        tbs.font = font;
        tbs.up = s.newDrawable("background", 0.35f, 0.35f, 0.35f, 1f);
        tbs.down = s.newDrawable("background", 0.15f, 0.15f, 0.15f, 1f);
        tbs.over = s.newDrawable("background", 0.45f, 0.45f, 0.45f, 1f);
        s.add("default", tbs);

        com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle ws = new com.badlogic.gdx.scenes.scene2d.ui.Window.WindowStyle();
        ws.titleFont = font;
        ws.background = s.newDrawable("background", 0.12f, 0.12f, 0.12f, 0.95f);
        s.add("default", ws);

        return s;
    }
}
