package fr.uca.marooned.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Disposable;

public class MapRenderer implements Disposable {
    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final int[] backgroundLayers;
    private final int[] foregroundLayers;

    public MapRenderer(String path) {
        map = new TmxMapLoader().load(path);
        renderer = new OrthogonalTiledMapRenderer(map);
        backgroundLayers = new int[] { layerIndex("Ground"), layerIndex("Walls") };
        foregroundLayers = new int[] { layerIndex("Foreground") };
    }

    public void renderBackground(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render(backgroundLayers);
    }

    public void renderForeground(OrthographicCamera camera) {
        renderer.setView(camera);
        renderer.render(foregroundLayers);
    }

    public TiledMap getMap() {
        return map;
    }

    @Override
    public void dispose() {
        renderer.dispose();
        map.dispose();
    }

    private int layerIndex(String name) {
        int index = map.getLayers().getIndex(name);
        if (index < 0) {
            throw new IllegalStateException("Calque absent de la carte : " + name);
        }
        return index;
    }
}
