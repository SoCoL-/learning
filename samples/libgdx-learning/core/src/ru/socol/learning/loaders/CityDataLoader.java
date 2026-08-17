package ru.socol.learning.loaders;

import com.badlogic.gdx.assets.AssetLoaderParameters;
import com.badlogic.gdx.assets.loaders.AsynchronousAssetLoader;
import com.badlogic.gdx.assets.AssetDescriptor;
import com.badlogic.gdx.assets.loaders.FileHandleResolver;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.Gdx;
import ru.socol.learning.model.CityData;

/**
 * Асинхронный загрузчик массива CityData с постобработкой ресурсов (приведение значений к Integer).
 */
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

        // Post-process resources: ensure values are Integer (avoid Float/Double issues)
        if (loaded != null) {
            for (CityData cd : loaded) {
                if (cd.resources != null) {
                    java.util.HashMap<String, Integer> conv = new java.util.HashMap<>();
                    for (java.util.Map.Entry entry : cd.resources.entrySet()) {
                        String k = (String) entry.getKey();
                        Object val = entry.getValue();
                        if (val instanceof Number) {
                            conv.put(k, ((Number) val).intValue());
                        } else {
                            try {
                                conv.put(k, Integer.parseInt(String.valueOf(val)));
                            } catch (Exception ex) {
                                conv.put(k, 0);
                            }
                        }
                    }
                    cd.resources = conv;
                    Gdx.app.log("CityDataLoader", "Converted resources for city='" + cd.name + "' -> " + cd.resources);
                }
            }
        }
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
