package ru.socol.learning.loaders;

import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import ru.socol.learning.model.CityData;

public class CityDataLoader extends AsynchronousAssetLoader<CityData[], CityDataLoader.CityDataParameter> {
    private CityData[] loaded;

    public static class CityDataParameter extends AssetLoaderParameters<CityData[]> {}

    public CityDataLoader(FileHandleResolver resolver) {
        super(resolver);
    }

    @Override
    public void loadAsync(com.badlogic.gdx.assets.AssetManager manager, String fileName, FileHandle file, CityDataParameter parameter) {
        Json json = new Json();
        loaded = json.fromJson(CityData[].class, file);
    }

    @Override
    public CityData[] loadSync(com.badlogic.gdx.assets.AssetManager manager, String fileName, FileHandle file, CityDataParameter parameter) {
        CityData[] result = loaded;
        loaded = null;
        return result;
    }

    @Override
    public Array<AssetDescriptor> getDependencies(String fileName, FileHandle file, CityDataParameter parameter) {
        return null;
    }
}
