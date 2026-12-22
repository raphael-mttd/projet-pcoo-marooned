package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.objects.RectangleMapObject;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import fr.uca.marooned.controller.PlayerController;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.ArrayList;
import java.util.List;

public class GameScreen extends ScreenAdapter {
    private static final float VIEW_WIDTH = 640;
    private static final float VIEW_HEIGHT = 480;
    private static final float MAP_WIDTH = 960;  // 30 tuiles x 32, provisoire
    private static final float MAP_HEIGHT = 640; // 20 tuiles x 32, provisoire
    private static final float PLAYER_SPEED = 175;

    private OrthographicCamera camera;
    private Viewport viewport;
    private MapRenderer mapRenderer;
    private EntityRenderer entityRenderer;
    private PlayerController controller;
    private Rectangle player; // provisoire, en attendant Player du Dev 2

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        mapRenderer = new MapRenderer("maps/test.tmx");
        entityRenderer = new EntityRenderer();
	player = new Rectangle(480, 320, 16, 24); // 16 au lieu de 24

        CollisionSystem collisionSystem = new CollisionSystem(loadWalls(), MAP_WIDTH, MAP_HEIGHT);
        controller = new PlayerController(collisionSystem, PLAYER_SPEED);
        Gdx.input.setInputProcessor(controller);
    }

    @Override
    public void render(float delta) {
        controller.update(player, delta);
        updateCamera();

        ScreenUtils.clear(0, 0, 0, 1);
        mapRenderer.renderBackground(camera);
        entityRenderer.draw(player, controller.getDirection(), delta, camera.combined);
        // Dessiné après Edward : il passe sous le feuillage
        mapRenderer.renderForeground(camera);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
    }

    @Override
    public void hide() {
        Gdx.input.setInputProcessor(null);
        dispose();
    }

    @Override
    public void dispose() {
        if (mapRenderer != null) {
            entityRenderer.dispose();
            mapRenderer.dispose();
            mapRenderer = null;
        }
    }

    private void updateCamera() {
        float halfWidth = VIEW_WIDTH / 2;
        float halfHeight = VIEW_HEIGHT / 2;
        camera.position.x = MathUtils.clamp(player.x + player.width / 2, halfWidth, MAP_WIDTH - halfWidth);
        camera.position.y = MathUtils.clamp(player.y + player.height / 2, halfHeight, MAP_HEIGHT - halfHeight);
        camera.update();
    }

    // Provisoire, en attendant le GameWorldData du Dev 1
    private List<Rectangle> loadWalls() {
        List<Rectangle> walls = new ArrayList<>();
        for (RectangleMapObject object : mapRenderer.getMap().getLayers().get("Collisions")
                .getObjects().getByType(RectangleMapObject.class)) {
            walls.add(object.getRectangle());
        }
        return walls;
    }
}
