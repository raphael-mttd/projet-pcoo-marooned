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
import fr.uca.marooned.controller.AmbushMoveStrategy;
import fr.uca.marooned.controller.BossMoveStrategy;
import fr.uca.marooned.controller.AttackController;
import fr.uca.marooned.controller.DialogueController;
import fr.uca.marooned.controller.EndingController;
import fr.uca.marooned.controller.FadeController;
import fr.uca.marooned.controller.FleeMoveStrategy;
import fr.uca.marooned.controller.GameState;
import fr.uca.marooned.controller.HealController;
import fr.uca.marooned.controller.InteractionController;
import fr.uca.marooned.controller.MonsterController;
import fr.uca.marooned.controller.OpeningController;
import fr.uca.marooned.controller.PauseController;
import fr.uca.marooned.controller.PlayerController;
import fr.uca.marooned.controller.PuzzleController;
import fr.uca.marooned.controller.RewardController;
import fr.uca.marooned.controller.SpawnPatrolStrategy;
import fr.uca.marooned.controller.WorldState;
import fr.uca.marooned.engine.exception.DataParsingException;
import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.factory.EntityFactory;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.engine.io.JsonDataLoader;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.engine.io.TiledMapParser;
import fr.uca.marooned.engine.world.CollisionZone;
import fr.uca.marooned.engine.world.GameWorldData;
import fr.uca.marooned.engine.world.PlayerSpawn;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Campfire;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.EscapeRope;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PressurePlate;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.model.Sign;
import fr.uca.marooned.model.Portal;
import fr.uca.marooned.physics.CollisionSystem;
import fr.uca.marooned.ui.DialogBox;
import fr.uca.marooned.ui.Hud;
import fr.uca.marooned.ui.BossBar;
import fr.uca.marooned.ui.KeyHelp;
import fr.uca.marooned.ui.PauseMenu;
import fr.uca.marooned.ui.ScreenFade;
import fr.uca.marooned.ui.ScreenManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Écran de jeu : coordonne les contrôleurs, le monde et l'affichage, à chaque image. */
public class GameScreen extends ScreenAdapter {

	private static final float VIEW_WIDTH = 640;
	private static final float VIEW_HEIGHT = 480;
	private static final float PAUSE_DARKNESS = 0.75f; // assombrit le jeu derrière le menu pause
	private static final String START_MAP = "maps/spawn.tmx";

	private OrthographicCamera camera;
	private Viewport viewport;
	private WorldRenderer worldRenderer;
	private MapTransition transition; // le défilement en cours, ou null
	private PlayerController controller;
	private GameWorldData world;
	private Player player;
	private DialogBox dialogBox;
	private DialogueController dialogues;
	private InteractionController interactions;
	private EndingController ending; // la scène de fin du jeu
	private MonsterController monsters;
	private AttackController attacks; // les coups d'Edward
	private PuzzleController puzzle; // l'énigme des dalles
	private OpeningController openings; // les portes et les grilles qui s'ouvrent
	private RewardController rewards; // les objets gardés par des monstres
	private HealController heal; // les noix de coco mangées
	private String mapPath; // la carte affichée
	private PauseController pause; // les choix du menu pause
	private PauseMenu pauseMenu; // dessine le menu pause
	private KeyHelp keyHelp; // l'aide aux touches, en bas à droite
	private BossBar bossBar; // la vie du boss, pendant le combat
	private Hud hud;
	private ScreenFade fade; // dessine le voile noir
	private FadeController spawnFade; // le fondu quand Edward apparaît ou meurt
	private Map<String, ItemDefinition> items; // le contenu de items.json
	private final Map<String, GameWorldData> visitedWorlds = new HashMap<>(); // cartes déjà chargées
	private final ScreenShake shake = new ScreenShake(); // l'écran tremble quand la grille s'ouvre
	private CollisionSystem collisionSystem;
	private final ScreenManager screens;
	private final GameState savedGame; // la partie à reprendre, ou null pour une nouvelle

	public GameScreen(ScreenManager screens, GameState savedGame) {
		this.screens = screens;
		this.savedGame = savedGame;
	}

	@Override
	public void show() {
		camera = new OrthographicCamera();
		viewport = new FitViewport(VIEW_WIDTH, VIEW_HEIGHT, camera);
		dialogBox = new DialogBox();
		fade = new ScreenFade();
		spawnFade = new FadeController();
		pause = new PauseController();
		pauseMenu = new PauseMenu();
		keyHelp = new KeyHelp();
		bossBar = new BossBar();
		dialogues = new DialogueController(loadDialogues(), dialogBox);
		items = loadItems();
		hud = new Hud(items);
		ending = new EndingController(dialogues);
		monsters = new MonsterController();
		attacks = new AttackController();
		heal = new HealController(dialogues);
		rewards = new RewardController();
		puzzle = new PuzzleController();
		openings = new OpeningController();
		worldRenderer = new WorldRenderer(ending, attacks, heal, rewards, puzzle, openings);

		visitedWorlds.clear();
		player = null;
		if (savedGame == null) {
			enterMap(START_MAP, "default");
		} else {
			restore(savedGame);
		}
	}

	/** Charge une carte et place Edward sur le point d'arrivée demandé. */
	private void enterMap(String path, String spawnId) {
		// Une carte déjà visitée est réutilisée : les objets ramassés le restent
		world = visitedWorlds.computeIfAbsent(path, this::loadWorld);

		PlayerSpawn spawn = findSpawn(path, spawnId);
		if (player == null) {
			player = createPlayer(spawn);
		} else {
			// Même Player d'une carte à l'autre : il garde sa vie et son inventaire
			player.setPosition(spawn.getX(), spawn.getY());
		}
		openMap(path);
	}

	/** Le point d'arrivée demandé sur une carte déjà chargée, ou celui par défaut. */
	private PlayerSpawn findSpawn(String path, String spawnId) {
		PlayerSpawn spawn = visitedWorlds.get(path).getPlayerSpawn(spawnId);
		if (spawn == null) {
			spawn = visitedWorlds.get(path).getDefaultPlayerSpawn();
		}
		if (spawn == null) {
			throw new IllegalStateException("Aucun PlayerSpawn dans la carte " + path);
		}
		return spawn;
	}

	/** Prend la photo de toute la partie, au feu de camp (patron Memento). */
	private GameState createState() {
		Map<String, WorldState> worlds = new HashMap<>();
		visitedWorlds.forEach((path, visited) -> worlds.put(path, new WorldState(visited.getEntities())));
		return new GameState(mapPath, player.getX(), player.getY(), player.getInventorySnapshot(),
			worlds, dialogues.save(), heal.getEaten());
	}

	/** Remet une partie neuve dans l'état de la photo. Edward revient avec toute sa vie. */
	private void restore(GameState state) {
		state.worlds().forEach((path, saved) -> {
			GameWorldData fresh = loadWorld(path);
			saved.applyTo(fresh.getEntities());
			visitedWorlds.put(path, fresh);
		});
		world = visitedWorlds.get(state.mapPath());
		player = createPlayer(findSpawn(START_MAP, "default")); // même vie et même vitesse qu'au début du jeu
		player.setPosition(state.x(), state.y());
		state.inventory().forEach(player::addItem);
		dialogues.restore(state.dialogues());
		heal.restore(state.eaten());
		hud.skipFoundEffect(player);
		openMap(state.mapPath());
	}

	/** Affiche la carte et prévient tous les contrôleurs. */
	private void openMap(String path) {
		mapPath = path;
		worldRenderer.setMap(path, world.getEntities(), toRectangles(world.getCollisionZones()));
		interactions = new InteractionController(world.getEntities(), items, dialogues);
		collisionSystem = createCollisionSystem();
		ending.enterMap(world.getEntities(), worldRenderer::getPath, collisionSystem);
		monsters.enterMap(world.getEntities(), collisionSystem, player);
		attacks.enterMap(world.getEntities());
		rewards.enterMap(world.getEntities());
		puzzle.enterMap(world.getEntities());
		openings.enterMap(world.getEntities(), collisionSystem);
		controller = new PlayerController(collisionSystem);
		Gdx.input.setInputProcessor(controller);
	}

	private CollisionSystem createCollisionSystem() {
		List<Rectangle> walls = toRectangles(world.getCollisionZones());
		for (Entity entity : world.getEntities()) {
			if (isBlocking(entity)) {
				walls.add(CollisionSystem.boxOf(entity));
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
		if (player.isAlive() && controller.consumePause()) {
			pause.open();
			Gdx.input.setInputProcessor(pause); // le clavier commande le menu, plus Edward
		}
		if (pause.isOpen()) {
			renderPause();
			return;
		}
		spawnFade.update(delta);
		if (spawnFade.isFadeOutFinished()) {
			screens.showGameOver();
			return; // cet écran vient d'être libéré, on ne dessine plus rien
		}
		// Une fois Edward mort, tout s'arrête pendant que l'écran s'assombrit
		Vector2 direction = player.isAlive() ? updateGame(delta) : Vector2.Zero;
		if (ending.isVictory()) {
			screens.showVictory();
			return;
		}
		if (!player.isAlive()) {
			spawnFade.startFadeOut();
		}
		draw(direction, delta);
	}

	/** Le jeu figé, assombri, avec le menu par-dessus. Puis applique le choix du joueur, s'il en a validé un. */
	private void renderPause() {
		draw(Vector2.Zero, 0); // delta nul : aucune animation n'avance
		fade.render(PAUSE_DARKNESS);
		pauseMenu.render(pause.getSelected());

		PauseController.Choice choice = pause.consumeChoice();
		if (choice == PauseController.Choice.RESUME) {
			pause.close();
			Gdx.input.setInputProcessor(controller);
		} else if (choice == PauseController.Choice.RESTART) {
			screens.startGame();
		} else if (choice == PauseController.Choice.QUIT) {
			screens.showMenu();
		}
	}

	/** Fait avancer la partie d'une image, et renvoie la direction dans laquelle marche Edward. */
	private Vector2 updateGame(float delta) {
		boolean interact = controller.consumeInteract();
		boolean attack = controller.consumeAttack();
		boolean eat = controller.consumeHeal();
		if (controller.consumeHelp()) {
			keyHelp.toggle();
		}
		heal.update(delta);
		openings.update(delta);
		if (controller.consumeRefuse()) {
			dialogues.refuse(); // sans effet s'il n'y a pas de question
		}
		dialogues.choose(controller.consumeChoice()); // pareil : 0 si aucune touche
		if (transition != null) {
			updateTransition(delta);
		} else {
			if (!ending.isPlaying()) {
				interactions.update(player, interact);
			}
			ending.update(player, delta);
		}
		Door openedDoor = interactions.getOpenedDoor();
		if (openedDoor != null) {
			openings.start(openedDoor);
		}
		if (interactions.hasRested()) {
			screens.saveCheckpoint(createState());
		}
		Portal portal = interactions.getUsedPortal();
		if (portal != null) {
			changeMap(portal);
		}
		Vector2 direction = Vector2.Zero;
		if (transition != null) {
			direction = transition.getSide(); // Edward marche sur place pendant le défilement
		} else if (!dialogues.isTalking() && !ending.isOnBoard()) {
			// Edward et les monstres s'arrêtent pendant une conversation et sur le bateau
			controller.update(player, delta);
			direction = controller.getDirection();
			attacks.update(player, direction, attack, delta);
			Monster hit = attacks.consumeHit();
			if (hit != null) {
				monsters.push(hit, attacks.getAim());
			}
			monsters.update(player, delta);
			rewards.update(delta);
			puzzle.update(player, delta);
			PuzzleGate openedGate = puzzle.consumeOpenedGate();
			if (openedGate != null) {
				openings.start(openedGate);
				shake.start();
			}
			if (eat) {
				heal.eatCoconut(player);
			}
		} else {
			attacks.update(player, Vector2.Zero, false, delta); // termine le coup en cours, sans en donner d'autre
		}
		return direction;
	}

	/** Dessine le monde, puis l'interface, puis le voile noir. */
	private void draw(Vector2 direction, float delta) {
		updateCamera();
		shake.update(delta);
		camera.translate(0, shake.getOffset());
		camera.update();
		if (transition != null) {
			transition.shiftCamera(camera);
		}
		worldRenderer.render(camera, player, direction, delta, !player.isAlive() || monsters.isPlayerVisible());
		if (transition != null) {
			transition.renderOldView();
		}
		hud.render(player, delta);
		Monster boss = monsters.getFightingBoss();
		if (boss != null && !dialogues.isTalking()) {
			bossBar.render(boss);
		}
		dialogBox.render();
		if (player.isAlive() && !dialogues.isTalking() && !ending.isOnBoard() && !pause.isOpen()) {
			keyHelp.render(); // cachée pendant un dialogue, qui prend la même place
		}
		String prompt = interactions.getPrompt();
		if (prompt != null && player.isAlive()) {
			dialogBox.renderPrompt(prompt);
		}
		float darkness = Math.max(ending.getDarkness(), spawnFade.getDarkness());
		if (darkness > 0) {
			fade.render(darkness); // en dernier, pour assombrir aussi le HUD
		}
	}

	private void changeMap(Portal portal) {
                Vector2 side = sideOf(portal);
                if (!side.isZero()) {
                        updateCamera();
                        worldRenderer.render(camera, player, Vector2.Zero, 0, false); // sans Edward, sinon on le verrait deux fois
                        transition = new MapTransition(captureView(), side);
                } else {
                        spawnFade = new FadeController(); // grotte ou corde : pas de défilement, l'écran sort du noir
                }
                // Écart entre Edward et le milieu du portail, à garder de l'autre côté
                float offsetX = player.getX() + player.getWidth() / 2 - portal.getX() - portal.getWidth() / 2;
                float offsetY = player.getY() + player.getHeight() / 2 - portal.getY() - portal.getHeight() / 2;
                enterMap(portal.getTargetMap(), portal.getTargetSpawnId());
                if (side.x != 0) {
                        player.setPosition(player.getX(), player.getY() + offsetY); // passage à gauche ou à droite
                } else if (side.y != 0) {
                        player.setPosition(player.getX() + offsetX, player.getY()); // passage en haut ou en bas
                }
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
		if (worldRenderer != null) {
			worldRenderer.dispose();
			worldRenderer = null;
			dialogBox.dispose();
			hud.dispose();
			fade.dispose();
			pauseMenu.dispose();
			keyHelp.dispose();
			bossBar.dispose();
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

	/** La fabrique de base, avec en plus les types Tiled « Boat » et « Campfire », et les stratégies « patrol », « patrol_vertical », « chase », « ambush », « boss » et « flee ». */
	private EntityFactory createEntityFactory() {
		EntityFactory factory = new EntityFactory();
		factory.registerCreator("Boat", data -> new Boat(
			data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerCreator("Campfire", data -> new Campfire(
			data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerCreator("PressurePlate", data -> new PressurePlate(
			data.getId(), PressurePlate.Symbol.valueOf(data.getRequiredString("symbol").toUpperCase()), data.getRequiredInt("order"),
			data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerCreator("PuzzleGate", data -> new PuzzleGate(
			data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerCreator("Sign", data -> new Sign(
			data.getId(), data.getRequiredString("text"), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		// « guards » : identifiants Tiled des gardiens, séparés par des virgules
		factory.registerCreator("GuardedItem", data -> new GuardedItem(
			data.getId(), data.getRequiredString("itemId"), List.of(data.getRequiredString("guards").trim().split("\\s*,\\s*")),
			data.getOptionalBoolean("dropped", false),
			data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerCreator("EscapeRope", data -> new EscapeRope(
			data.getId(), data.getRequiredString("targetMap"), data.getRequiredString("targetSpawnId"),
			List.of(data.getRequiredString("guards").trim().split("\\s*,\\s*")),
			data.getX(), data.getY(), data.getWidth(), data.getHeight()));
		factory.registerMoveStrategy("patrol", () -> new SpawnPatrolStrategy(false));
		factory.registerMoveStrategy("patrol_vertical", () -> new SpawnPatrolStrategy(true));
		// Sans cible au départ : MonsterController lui donne Edward
		factory.registerMoveStrategy("chase", () -> new ChaseMoveStrategy(0));
		factory.registerMoveStrategy("ambush", AmbushMoveStrategy::new);
		factory.registerMoveStrategy("boss", BossMoveStrategy::new);
		factory.registerMoveStrategy("flee", FleeMoveStrategy::new);
		return factory;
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
			JsonDataLoader loader = new JsonDataLoader();
			Map<String, NpcDialogue> dialogues = new HashMap<>(loader.loadDialogues("data/dialogues.json"));
			dialogues.putAll(loader.loadDialogues("data/hints.json")); // les indices de Barnaby
			return dialogues;
		} catch (DataParsingException e) {
			throw new IllegalStateException(
				"Impossible de charger les dialogues",
				e
			);
		}
	}

	private Map<String, ItemDefinition> loadItems() {
		try {
			JsonDataLoader loader = new JsonDataLoader();
			Map<String, ItemDefinition> items = new LinkedHashMap<>(loader.loadItems("data/items.json"));
			items.putAll(loader.loadItems("data/grotte_items.json")); // la torche de la grotte
			return items;
		} catch (DataParsingException e) {
			throw new IllegalStateException("Impossible de charger les objets", e);
		}
	}

	/** On ne traverse ni les PNJ, ni les feux de camp, ni les portes fermées. */
	private boolean isBlocking(Entity entity) {
		return entity instanceof NPC || entity instanceof Campfire || entity instanceof Sign
			|| (entity instanceof Door door && !door.isOpen())
			|| (entity instanceof PuzzleGate gate && !gate.isOpen());
	}
}
