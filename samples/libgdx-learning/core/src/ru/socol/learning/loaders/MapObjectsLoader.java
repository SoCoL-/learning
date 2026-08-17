package ru.socol.learning.loaders;

import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.Gdx;
import ru.socol.learning.model.MapObjectData;

/**
 * Асинхронный загрузчик массива MapObjectData.
 */
public class MapObjectsLoader extends AsynchronousAssetLoader<MapObjectData[], MapObjectsLoader.MapObjectsParameter> {
    private MapObjectData[] loaded;

    public static class MapObjectsParameter extends AssetLoaderParameters<MapObjectData[]> {}

    public MapObjectsLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override
    public void loadAsync(com.badlogic.gdx.assets.AssetManager manager, String fileName, FileHandle file, MapObjectsParameter parameter) {
        Json json = new Json();
        loaded = json.fromJson(MapObjectData[].class, file);
        Gdx.app.log("MapObjectsLoader", "Loaded " + (loaded != null ? loaded.length : 0) + " map objects from " + fileName);
    }

    @Override
    public MapObjectData[] loadSync(com.badlogic.gdx.assets.AssetManager manager, String fileName, FileHandle file, MapObjectsParameter parameter) {
        MapObjectData[] result = loaded;
        loaded = null;
        return result;
    }

    @Override
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, MapObjectsParameter parameter) {
        return null;
    }
}
