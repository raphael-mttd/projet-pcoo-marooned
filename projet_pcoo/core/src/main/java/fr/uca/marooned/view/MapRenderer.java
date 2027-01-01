package fr.uca.marooned.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTile;
import com.badlogic.gdx.maps.tiled.TiledMapTileSet;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.maps.MapLayer;
import com.badlogic.gdx.maps.MapObject;
import com.badlogic.gdx.maps.objects.PolylineMapObject;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;
import java.util.List;

public class MapRenderer implements Disposable {
    private static final float TRIM = 0.01f; // bord de tuile ignoré, en pixels de l'image

    private final TiledMap map;
    private final OrthogonalTiledMapRenderer renderer;
    private final int[] backgroundLayers;
    private final int[] foregroundLayers;

    public MapRenderer(String path) {
        map = new TmxMapLoader().load(path);
        trimTiles();
        renderer = new OrthogonalTiledMapRenderer(map);
        backgroundLayers = new int[] { layerIndex("Ground"), layerIndex("Walls") };
        foregroundLayers = new int[] { layerIndex("Foreground") };
    }

    /** Rogne à peine chaque tuile : sinon la couleur de sa voisine dans l'image dessine de fines lignes. */
    private void trimTiles() {
        for (TiledMapTileSet tileSet : map.getTileSets()) {
            for (TiledMapTile tile : tileSet) {
                TextureRegion region = tile.getTextureRegion();
                float trimX = TRIM / region.getTexture().getWidth();
                float trimY = TRIM / region.getTexture().getHeight();
                region.setRegion(region.getU() + trimX, region.getV() + trimY,
                        region.getU2() - trimX, region.getV2() - trimY);
            }
        }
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

    /** Vrai si la carte a la propriété Tiled « dark » : on n'y voit que ce qu'Edward peut voir. */
    public boolean isDark() {
        return map.getProperties().get("dark", false, Boolean.class);
    }

    /** Les salles éclairées : les rectangles du calque Tiled « LitRooms », s'il existe. */
    public List<Rectangle> getLitRooms() {
        List<Rectangle> rooms = new ArrayList<>();
        MapLayer layer = map.getLayers().get("LitRooms");
        if (layer != null) {
            for (RectangleMapObject room : layer.getObjects().getByType(RectangleMapObject.class)) {
                rooms.add(room.getRectangle());
            }
        }
        return rooms;
    }

    /** Points de la ligne brisée qui porte ce nom dans le calque Tiled « Cutscene ». */
    public List<Vector2> getPath(String name) {
        MapLayer layer = map.getLayers().get("Cutscene");
        MapObject object = layer == null ? null : layer.getObjects().get(name);
        if (!(object instanceof PolylineMapObject line)) {
            throw new IllegalStateException("Trajet absent du calque Cutscene : " + name);
        }
        float[] vertices = line.getPolyline().getTransformedVertices(); // x, y, x, y...
        List<Vector2> path = new ArrayList<>();
        for (int i = 0; i < vertices.length; i += 2) {
            path.add(new Vector2(vertices[i], vertices[i + 1]));
        }
        return path;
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
