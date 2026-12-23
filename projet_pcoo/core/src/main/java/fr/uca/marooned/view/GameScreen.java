package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import fr.uca.marooned.controller.DialogueController;
import fr.uca.marooned.controller.PlayerController;
import fr.uca.marooned.engine.exception.DataParsingException;
import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.io.JsonDataLoader;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.engine.io.TiledMapParser;
import fr.uca.marooned.engine.world.CollisionZone;
import fr.uca.marooned.engine.world.GameWorldData;
import fr.uca.marooned.engine.world.PlayerSpawn;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import fr.uca.marooned.ui.DialogBox;
import fr.uca.marooned.controller.ItemController;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.WorldItem;
import fr.uca.marooned.ui.Hud;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class GameScreen extends ScreenAdapter {

	private static final float VIEW_WIDTH = 640;
	private static final float VIEW_HEIGHT = 480;
	private static final String MAP_PATH = "maps/test.tmx";

	private OrthographicCamera camera;
	private Viewport viewport;
	private MapRenderer mapRenderer;
	private EntityRenderer entityRenderer;
	private PlayerController controller;
	private GameWorldData world;
	private Player player;
	private DialogBox dialogBox;
	private DialogueController dialogues;
	private ItemController items;
	private Hud hud;

	@Override
	public void show() {
		camera = new OrthographicCamera();
		viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
		mapRenderer = new MapRenderer(MAP_PATH);
		entityRenderer = new EntityRenderer();
		world = loadWorld(MAP_PATH);
		player = createPlayer(world.getDefaultPlayerSpawn());

		List<Rectangle> walls = toRectangles(world.getCollisionZones());
		for (Entity entity : world.getEntities()) {
			if (entity instanceof NPC) {
				// on ne traverse pas les PNJ
				walls.add(
					new Rectangle(
						entity.getX(),
						entity.getY(),
						entity.getWidth(),
						entity.getHeight()
					)
				);
			}
		}
		CollisionSystem collisionSystem = new CollisionSystem(
			walls,
			world.getMetadata().getWorldWidthInPixels(),
			world.getMetadata().getWorldHeightInPixels()
		);
		controller = new PlayerController(collisionSystem);
		Gdx.input.setInputProcessor(controller);

		dialogBox = new DialogBox();
		hud = new Hud();
		items = new ItemController(world.getEntities(), loadItems());
		dialogues = new DialogueController(
			world.getEntities(),
			loadDialogues(),
			dialogBox
		);
	}

	@Override
	public void render(float delta) {
		boolean interact = controller.consumeInteract();
		boolean wasTalking = dialogues.isTalking();
		dialogues.update(player, interact);
		items.update(player, interact && !wasTalking && !dialogues.isTalking());
		Vector2 direction = Vector2.Zero;
		if (!dialogues.isTalking()) {
			// Edward reste immobile pendant une conversation
			controller.update(player, delta);
			direction = controller.getDirection();
		}
		updateCamera();

		ScreenUtils.clear(0, 0, 0, 1);
		mapRenderer.renderBackground(camera);
		drawItems();
		drawNpcs(true); // ceux qui sont derrière Edward
		entityRenderer.draw(player, direction, delta, camera.combined);
		drawNpcs(false); // ceux qui sont devant lui
		// Dessiné après les personnages : ils passent sous le feuillage
		mapRenderer.renderForeground(camera);
		hud.render(player);
		dialogBox.render();
		String prompt = dialogues.getPrompt();
		if (prompt == null && !dialogues.isTalking()) {
		    prompt = items.getPrompt();
		}
		if (prompt != null) {
			dialogBox.renderPrompt(prompt);
		}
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
			dialogBox.dispose();
			hud.dispose();
		}
	}

	private void updateCamera() {
		float halfWidth = VIEW_WIDTH / 2;
		float halfHeight = VIEW_HEIGHT / 2;
		camera.position.x = MathUtils.clamp(
			player.getX() + player.getWidth() / 2,
			halfWidth,
			world.getMetadata().getWorldWidthInPixels() - halfWidth
		);
		camera.position.y = MathUtils.clamp(
			player.getY() + player.getHeight() / 2,
			halfHeight,
			world.getMetadata().getWorldHeightInPixels() - halfHeight
		);
		camera.update();
	}

	private GameWorldData loadWorld(String path) {
		try {
			return new TiledMapParser().parse(path);
		} catch (MapLoadingException e) {
			throw new IllegalStateException(
				"Impossible de charger la carte " + path,
				e
			);
		}
	}

	private Player createPlayer(PlayerSpawn spawn) {
		if (spawn == null) {
			throw new IllegalStateException(
				"Aucun PlayerSpawn dans la carte " + MAP_PATH
			);
		}
		return new Player(
			"edward",
			spawn.getX(),
			spawn.getY(),
			spawn.getWidth(),
			spawn.getHeight(),
			spawn.getMaxHp(),
			spawn.getSpeed()
		);
	}

	private List<Rectangle> toRectangles(List<CollisionZone> zones) {
		List<Rectangle> walls = new ArrayList<>();
		for (CollisionZone zone : zones) {
			walls.add(
				new Rectangle(
					zone.getX(),
					zone.getY(),
					zone.getWidth(),
					zone.getHeight()
				)
			);
		}
		return walls;
	}

	private void drawNpcs(boolean behind) {
		for (Entity entity : world.getEntities()) {
			if (
				entity instanceof NPC npc &&
				npc.getY() > player.getY() == behind
			) {
				entityRenderer.drawNpc(npc, camera.combined);
			}
		}
	}

	private Map<String, NpcDialogue> loadDialogues() {
		try {
			return new JsonDataLoader().loadDialogues("data/dialogues.json");
		} catch (DataParsingException e) {
			throw new IllegalStateException(
				"Impossible de charger les dialogues",
				e
			);
		}
	}

	
	private void drawItems() {
	    for (Entity entity : world.getEntities()) {
	        if (entity instanceof WorldItem item && !item.isCollected()) {
	            entityRenderer.drawItem(item, camera.combined);
	        }
	    }
	}
	
	private Map<String, ItemDefinition> loadItems() {
	    try {
	        return new JsonDataLoader().loadItems("data/items.json");
	    } catch (DataParsingException e) {
	        throw new IllegalStateException("Impossible de charger les objets", e);
	    }
	}
}
