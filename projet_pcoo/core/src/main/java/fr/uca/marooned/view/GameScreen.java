package fr.uca.marooned.view;

import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.controller.PlayerController;

public class GameScreen extends ScreenAdapter {
    private static final float VIEW_WIDTH = 640;
    private static final float VIEW_HEIGHT = 480;
    
    private static final float MAP_WIDTH = 960;  // 30 tuiles x 32, provisoire
	private static final float MAP_HEIGHT = 640; // 20 tuiles x 32, provisoire
	private static final float PLAYER_SPEED = 175;

	private PlayerController controller;
	private ShapeRenderer shapes;
	private Rectangle player; // provisoire, en attendant Player du Dev 2

    private OrthographicCamera camera;
    private Viewport viewport;
    private TiledMap map;
    private OrthogonalTiledMapRenderer renderer;

    

    @Override
    public void show() {
        camera = new OrthographicCamera();
        viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
        map = new TmxMapLoader().load("maps/test.tmx");
        renderer = new OrthogonalTiledMapRenderer(map);
        
		shapes = new ShapeRenderer();
		player = new Rectangle(480, 320, 24, 24);
		controller = new PlayerController();
		Gdx.input.setInputProcessor(controller);
    }

    @Override
	public void render(float delta) {
	    updatePlayer(delta);
	    updateCamera();
	
	    ScreenUtils.clear(0, 0, 0, 1);
	    renderer.setView(camera);
	    renderer.render();
	
	    shapes.setProjectionMatrix(camera.combined);
	    shapes.begin(ShapeRenderer.ShapeType.Filled);
	    shapes.setColor(Color.RED);
	    shapes.rect(player.x, player.y, player.width, player.height);
	    shapes.end();
	}
	
	private void updatePlayer(float delta) {
	    Vector2 direction = controller.getDirection();
	    player.x += direction.x * PLAYER_SPEED * delta;
	    player.y += direction.y * PLAYER_SPEED * delta;
	}
	
	private void updateCamera() {
	    float halfWidth = VIEW_WIDTH / 2;
	    float halfHeight = VIEW_HEIGHT / 2;
	    camera.position.x = MathUtils.clamp(player.x + player.width / 2, halfWidth, MAP_WIDTH - halfWidth);
	    camera.position.y = MathUtils.clamp(player.y + player.height / 2, halfHeight, MAP_HEIGHT - halfHeight);
	    camera.update();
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
        if (map != null) {
            renderer.dispose();
            shapes.dispose();
            map.dispose();
            map = null;
        }
    }
}
