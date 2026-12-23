package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.HdpiUtils;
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
import fr.uca.marooned.model.Portal;
import fr.uca.marooned.physics.CollisionSystem;
import fr.uca.marooned.ui.DialogBox;
import fr.uca.marooned.controller.InteractionController;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.WorldItem;
import fr.uca.marooned.ui.Hud;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.ui.ScreenFade;
import fr.uca.marooned.ui.ScreenManager;
import fr.uca.marooned.engine.factory.EntityFactory;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.controller.Cutscene;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class GameScreen extends ScreenAdapter {

	private static final float VIEW_WIDTH = 640;
	private static final float VIEW_HEIGHT = 480;
	private static final String MAP_PATH = "maps/test.tmx";

	private OrthographicCamera camera;
	private Viewport viewport;
	private MapRenderer mapRenderer;
	private MapTransition transition; // le défilement en cours, ou null
	private EntityRenderer entityRenderer;
	private PlayerController controller;
	private GameWorldData world;
	private Player player;
	private DialogBox dialogBox;
	private DialogueController dialogues;
	private InteractionController interactions;
	private Hud hud;
	private ScreenFade fade; // le fondu au noir du départ
	private Map<String, ItemDefinition> items; // le contenu de items.json
	private final Map<String, GameWorldData> visitedWorlds = new HashMap<>(); // cartes déjà chargées
	private CollisionSystem collisionSystem;
	private final ScreenManager screens;
	private Boat boat; // le bateau de la carte, ou null s'il n'y en a pas
	private static final String GUIDE_ID = "barnaby"; // le PNJ qui mène au bateau
	private static final float WALK_SPEED = 130; // vitesse de Barnaby, en pixels par seconde
	private static final float BOAT_SPEED = 60;
	private Cutscene cutscene; // la scène de fin en cours, ou null avant la fin du jeu

	public GameScreen(ScreenManager screens) {
	    this.screens = screens;
	}

	@Override
	public void show() {
		camera = new OrthographicCamera();
		viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
		entityRenderer = new EntityRenderer();
		dialogBox = new DialogBox();
		hud = new Hud();
		fade = new ScreenFade();
		dialogues = new DialogueController(loadDialogues(), dialogBox);
		items = loadItems();

		visitedWorlds.clear();
		player = null;
		enterMap(MAP_PATH, "default");
	}

	/** Charge une carte et place Edward sur le point d'arrivée demandé. */
	private void enterMap(String path, String spawnId) {
		// Une carte déjà visitée est réutilisée : les objets ramassés le restent
		world = visitedWorlds.computeIfAbsent(path, this::loadWorld);

		PlayerSpawn spawn = world.getPlayerSpawn(spawnId);
		if (spawn == null) {
			spawn = world.getDefaultPlayerSpawn();
		}
		if (spawn == null) {
			throw new IllegalStateException("Aucun PlayerSpawn dans la carte " + path);
		}
		if (player == null) {
			player = createPlayer(spawn);
		} else {
			// Même Player d'une carte à l'autre : il garde sa vie et son inventaire
			player.setPosition(spawn.getX(), spawn.getY());
		}

		if (mapRenderer != null) {
			mapRenderer.dispose();
		}
		mapRenderer = new MapRenderer(path);
		interactions = new InteractionController(world.getEntities(), items, dialogues);
		boat = findBoat();
		collisionSystem = createCollisionSystem();
		controller = new PlayerController(collisionSystem);
		Gdx.input.setInputProcessor(controller);
	}

	private CollisionSystem createCollisionSystem() {
		List<Rectangle> walls = toRectangles(world.getCollisionZones());
		for (Entity entity : world.getEntities()) {
			if (isBlocking(entity)) {
			    walls.add(boxOf(entity));
			}
		}
		return new CollisionSystem(
			walls,
			world.getMetadata().getWorldWidthInPixels(),
			world.getMetadata().getWorldHeightInPixels()
		);
	}

	@Override
	public void render(float delta) {
		boolean interact = controller.consumeInteract();
		if (transition != null) {
			updateTransition(delta);
		} else if (isCutscenePlaying()) {
		    cutscene.update(delta);
		    if (cutscene.isFinished()) {
		        boat.setReady(true);
		    }
		} else {
		    interactions.update(player, interact);
		}
		Door openedDoor = interactions.getOpenedDoor();
		if (openedDoor != null) {
		    collisionSystem.removeWall(boxOf(openedDoor));
		}
		Portal portal = interactions.getUsedPortal();
		if (portal != null) {
			changeMap(portal);
		}
		Vector2 direction = Vector2.Zero;
		if (transition != null) {
			direction = transition.getSide(); // Edward marche sur place pendant le défilement
		} else if (!dialogues.isTalking() && !isOnBoard()) {
			// Edward reste immobile pendant une conversation et sur le bateau
			controller.update(player, delta);
			direction = controller.getDirection();
		}
		if (boat != null && cutscene == null && dialogues.isStoryFinished()) {
		    startCutscene();
		}
		if (isOnBoard()) {
			if (cutscene.getActor() != boat) {
				startDeparture();
			} else if (cutscene.isFinished()) {
				screens.showVictory();
				return;
			}
		}
		if (!player.isAlive()) {
		    screens.showGameOver();
		    return; // cet écran vient d'être libéré, on ne dessine plus rien
		}
		updateCamera();
		if (transition != null) {
			transition.shiftCamera(camera);
		}
		drawWorld(direction, delta, true);
		if (transition != null) {
			transition.renderOldView();
		}
		hud.render(player);
		dialogBox.render();
		String prompt = interactions.getPrompt();
		if (prompt != null) {
			dialogBox.renderPrompt(prompt);
		}
		if (isOnBoard()) {
			// En dernier, pour assombrir aussi le HUD
			fade.render(cutscene.getProgress());
		}
	}

	/** Dessine la carte et tout ce qu'elle contient, avec ou sans Edward. */
	private void drawWorld(Vector2 direction, float delta, boolean withPlayer) {
		ScreenUtils.clear(0, 0, 0, 1);
		mapRenderer.renderBackground(camera);
		drawDoors();
		if (boat != null) {
			entityRenderer.drawBoat(boat, camera.combined);
		}
		drawItems();
		drawNpcs(true, delta); // ceux qui sont derrière Edward
		if (withPlayer) {
			entityRenderer.draw(player, direction, delta, camera.combined);
		}
		drawNpcs(false, delta); // ceux qui sont devant lui
		// Dessiné après les personnages : ils passent sous le feuillage
		mapRenderer.renderForeground(camera);
	}

	/** Passe à la carte du portail, en défilant si le portail est au bord de la carte. */
	private void changeMap(Portal portal) {
		Vector2 side = sideOf(portal);
		if (!side.isZero()) {
			updateCamera();
			drawWorld(Vector2.Zero, 0, false); // sans Edward, sinon on le verrait deux fois
			transition = new MapTransition(captureView(), side);
		}
		enterMap(portal.getTargetMap(), portal.getTargetSpawnId());
	}

	/** Côté de la carte où se trouve le portail, ou (0, 0) s'il n'est pas au bord. */
	private Vector2 sideOf(Portal portal) {
		if (portal.getX() <= 0) return new Vector2(-1, 0);
		if (portal.getY() <= 0) return new Vector2(0, -1);
		if (portal.getX() + portal.getWidth() >= world.getMetadata().getWorldWidthInPixels()) {
			return new Vector2(1, 0);
		}
		if (portal.getY() + portal.getHeight() >= world.getMetadata().getWorldHeightInPixels()) {
			return new Vector2(0, 1);
		}
		return new Vector2();
	}

	/** Photo de ce qui vient d'être dessiné, sans les bandes noires de la fenêtre. */
	private TextureRegion captureView() {
		return ScreenUtils.getFrameBufferTexture(
			HdpiUtils.toBackBufferX(viewport.getScreenX()),
			HdpiUtils.toBackBufferY(viewport.getScreenY()),
			HdpiUtils.toBackBufferX(viewport.getScreenWidth()),
			HdpiUtils.toBackBufferY(viewport.getScreenHeight())
		);
	}

	private void updateTransition(float delta) {
		transition.update(delta);
		if (transition.isFinished()) {
			transition.dispose();
			transition = null;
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
			fade.dispose();
			if (transition != null) {
				transition.dispose();
				transition = null;
			}
		}
	}

	/** La caméra suit Edward, sans sortir de la carte. */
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
	
	private void drawNpcs(boolean behind, float delta) {
	    for (Entity entity : world.getEntities()) {
	        if (entity instanceof NPC npc && npc.getY() > player.getY() == behind) {
	            boolean walking = isCutscenePlaying() && npc == cutscene.getActor();
	            entityRenderer.drawNpc(npc, walking ? cutscene.getDirection() : Vector2.Zero,
	                delta, camera.combined);
	        }
	    }
	}

	/** La fabrique de base, à laquelle on ajoute le type Tiled « Boat ». */
	private EntityFactory createEntityFactory() {
	    EntityFactory factory = new EntityFactory();
	    factory.registerCreator("Boat", data -> new Boat(
	        data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
	    return factory;
	}

	private boolean isCutscenePlaying() {
	    return cutscene != null && !cutscene.isFinished();
	}
	
	/** Barnaby part vers le bateau, en suivant le trajet dessiné dans Tiled. */
	private void startCutscene() {
	    NPC guide = findNpc(GUIDE_ID);
	    cutscene = new Cutscene(guide, mapRenderer.getPath(GUIDE_ID), WALK_SPEED);
	    collisionSystem.removeWall(boxOf(guide)); // il ne bloque plus son ancienne place
	}
	
	private boolean isOnBoard() {
		return boat != null && boat.isBoarded();
	}

	/** Edward s'installe dans le bateau, qui prend le large avec Barnaby. */
	private void startDeparture() {
		player.setPosition(boat.getX() + 41, boat.getY() + 20); // debout, à droite du mât
		cutscene = new Cutscene(boat, mapRenderer.getPath("boat"), BOAT_SPEED, player, findNpc(GUIDE_ID));
	}

	private NPC findNpc(String npcId) {
	    for (Entity entity : world.getEntities()) {
	        if (entity instanceof NPC npc && npc.getNpcId().equals(npcId)) {
	            return npc;
	        }
	    }
	    throw new IllegalStateException("PNJ absent de la carte : " + npcId);
	}
	
	private Boat findBoat() {
	    for (Entity entity : world.getEntities()) {
	        if (entity instanceof Boat found) {
	            return found;
	        }
	    }
	    return null;
	}

	private GameWorldData loadWorld(String path) {
		try {
			return new TiledMapParser(createEntityFactory()).parse(path);
		} catch (MapLoadingException e) {
			throw new IllegalStateException(
				"Impossible de charger la carte " + path,
				e
			);
		}
	}

	private Player createPlayer(PlayerSpawn spawn) {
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

	/** On ne traverse ni les PNJ, ni les portes fermées. */
	private boolean isBlocking(Entity entity) {
	    return entity instanceof NPC || (entity instanceof Door door && !door.isOpen());
	}
	
	private Rectangle boxOf(Entity entity) {
	    return new Rectangle(entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight());
	}
	
	private void drawDoors() {
	    for (Entity entity : world.getEntities()) {
	        if (entity instanceof Door door && !door.isOpen()) {
	            entityRenderer.drawDoor(door, camera.combined);
	        }
	    }
	}
	
}
