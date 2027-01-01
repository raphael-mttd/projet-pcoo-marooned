package fr.uca.marooned.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import fr.uca.marooned.physics.CollisionSystem;
import fr.uca.marooned.controller.AttackController;
import fr.uca.marooned.controller.EndingController;
import fr.uca.marooned.controller.FleeMoveStrategy;
import fr.uca.marooned.controller.HealController;
import fr.uca.marooned.controller.OpeningController;
import fr.uca.marooned.controller.PuzzleController;
import fr.uca.marooned.controller.RewardController;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Campfire;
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
import fr.uca.marooned.model.WorldItem;

import java.util.List;

/** Dessine la carte et tout ce qu'elle contient, dans le bon ordre. */
public class WorldRenderer implements Disposable {
    static final float WAVE_HEIGHT = 3; // de combien une vague soulève le bateau, en pixels
    private static final float WAVE_PERIOD = 2.4f; // durée d'une vague, en secondes : comme l'animation de sea.png

    private static final String TORCH = "torch"; // identifiant de la torche dans grotte_items.json

    private final EntityRenderer entityRenderer = new EntityRenderer();
    private final SightRenderer sight = new SightRenderer(); // cache ce qu'Edward ne voit pas
    private final WindRenderer wind = new WindRenderer(); // les rafales, dehors seulement
    private final MonsterFacings facings = new MonsterFacings(); // de quel côté regardent les monstres
    private float waveTime; // temps écoulé, pour faire monter et descendre le bateau
    private final EndingController ending; // sait si un PNJ est en train de marcher
    private final AttackController attacks; // sait qui frappe et qui est touché
    private final HealController heal; // sait si Edward vient de se soigner
    private final RewardController rewards; // sait si un objet est en train d'apparaître
    private final PuzzleController puzzle; // sait quelles dalles sont allumées
    private final OpeningController openings; // sait de combien une porte ou une grille est ouverte
    private MapRenderer mapRenderer;
    private List<Entity> entities; // tout ce qu'il y a sur la carte

    public WorldRenderer(EndingController ending, AttackController attacks, HealController heal,
            RewardController rewards, PuzzleController puzzle, OpeningController openings) {
        this.ending = ending;
        this.attacks = attacks;
        this.heal = heal;
        this.rewards = rewards;
        this.puzzle = puzzle;
        this.openings = openings;
    }

    /** Remplace la carte affichée. */
    public void setMap(String path, List<Entity> entities, List<Rectangle> walls) {
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
        mapRenderer = new MapRenderer(path);
        this.entities = entities;
        sight.setWalls(walls);
        facings.clear();
        wind.clear();
    }

    /** Points d'un trajet du calque « Cutscene » de la carte affichée. */
    public List<Vector2> getPath(String name) {
        return mapRenderer.getPath(name);
    }

    /** Dessine tout, du fond vers l'avant, avec ou sans Edward. */
    public void render(OrthographicCamera camera, Player player, Vector2 direction,
            float delta, boolean withPlayer) {
        ScreenUtils.clear(0, 0, 0, 1);
        waveTime += delta;
        if (mapRenderer.isDark()) {
            lookAround(player, delta);
        }
        mapRenderer.renderBackground(camera);
        drawObjects(camera);
        drawCharacters(camera, player, delta, true); // ceux qui sont derrière Edward
        if (withPlayer) {
            entityRenderer.draw(player, direction, delta, heal.isGlowing(), boatProjection(camera));
        }
        drawCharacters(camera, player, delta, false); // ceux qui sont devant lui
        if (attacks.isSwinging()) {
            entityRenderer.drawStrike(player, attacks.getAim(), camera.combined);
        }
        // Dessiné après les personnages : ils passent sous le feuillage
        mapRenderer.renderForeground(camera);
        if (mapRenderer.isDark()) {
            sight.render(camera.combined);
        } else {
            wind.update(camera, delta);
            wind.render(camera);
        }
        Monster damaged = attacks.getDamagedMonster();
        if (damaged != null) {
            // Tout devant, pour rester lisible sous un arbre
            entityRenderer.drawDamage(damaged, attacks.getLastDamage(), attacks.getHitSide(),
                    attacks.getDamageProgress(), camera.combined);
        }
        if (withPlayer && heal.getProgress() < 1) {
            entityRenderer.drawHeal(player, heal.getLastHeal(), heal.getProgress(), camera.combined);
        }
    }

    /** Met à jour ce qu'Edward voit. Il voit plus loin avec la torche, et toute la pièce dans une salle éclairée. */
    private void lookAround(Player player, float delta) {
        Vector2 eye = CollisionSystem.centerOf(player);
        boolean inLitRoom = mapRenderer.getLitRooms().stream().anyMatch(room -> room.contains(eye));
        sight.update(player.hasItem(TORCH), inLitRoom, delta);
        sight.lookFrom(eye);
    }

    /** Faux pour un monstre ou un objet caché par les murs d'une grotte. Une grille se voit toujours, comme les murs. */
    private boolean isInSight(Entity entity) {
        return !mapRenderer.isDark() || entity instanceof PuzzleGate || !sight.isHidden(CollisionSystem.boxOf(entity));
    }

    /** Portes, dalles, terre brûlée, corde, bateau et objets pas encore ramassés. */
    private void drawObjects(OrthographicCamera camera) {
        for (Entity entity : entities) {
            if (!isInSight(entity)) {
                continue;
            }
            if (entity instanceof Door door) {
                entityRenderer.drawDoor(door, openings.getProgress(door, door.isOpen()), camera.combined);
            } else if (entity instanceof Campfire campfire) {
                entityRenderer.drawScorch(campfire, camera.combined); // sous les personnages
            } else if (entity instanceof PressurePlate plate) {
                entityRenderer.drawPlate(plate, puzzle.getLight(plate), camera.combined);
            } else if (entity instanceof Boat boat) {
                entityRenderer.drawBoat(boat, waveRise(), camera.combined);
            } else if (entity instanceof EscapeRope rope && rope.isRevealed()) {
                entityRenderer.drawRope(rope, rewards.getProgress(rope), camera.combined);
            } else if (entity instanceof WorldItem item && isShown(item)) {
                entityRenderer.drawItem(item, rewards.getProgress(item), camera.combined);
            }
        }
    }

    /** De combien la vague soulève le bateau en ce moment, de 0 à WAVE_HEIGHT. */
    private float waveRise() {
        return WAVE_HEIGHT * (1 - MathUtils.cos(MathUtils.PI2 * waveTime / WAVE_PERIOD)) / 2;
    }

    /** Repère où dessiner Edward et Barnaby : à bord, ils montent et descendent avec le bateau. */
    private Matrix4 boatProjection(OrthographicCamera camera) {
        return ending.isOnBoard() ? new Matrix4(camera.combined).translate(0, waveRise(), 0) : camera.combined;
    }

    /** Faux pour un objet déjà ramassé, ou encore caché. */
    private boolean isShown(WorldItem item) {
        return !item.isCollected() && !(item instanceof GuardedItem guarded && !guarded.isRevealed());
    }

    /** PNJ, feux de camp, grilles, panneaux et monstres vivants (ou tout juste vaincus), soit derrière Edward, soit devant lui. */
    private void drawCharacters(OrthographicCamera camera, Player player, float delta, boolean behind) {
        for (Entity entity : entities) {
            if (entity.getY() > player.getY() != behind || !isInSight(entity)) {
                continue; // sera dessiné à l'autre passage, ou caché
            }
            if (entity instanceof NPC npc) {
                entityRenderer.drawNpc(npc, ending.getDirectionOf(npc), delta, boatProjection(camera));
            } else if (entity instanceof Campfire campfire) {
                entityRenderer.drawCampfire(campfire, delta, camera.combined);
            } else if (entity instanceof PuzzleGate gate) {
                entityRenderer.drawGate(gate, openings.getProgress(gate, gate.isOpen()), camera.combined);
            } else if (entity instanceof Sign sign) {
                entityRenderer.drawSign(sign, camera.combined);
            } else if (entity instanceof Monster monster
                    && (monster.isAlive() || attacks.isHurt(monster)) && attacks.isVisible(monster)) {
                boolean hurt = attacks.isHurt(monster);
                Facing facing = facings.getFacing(monster, hurt, delta);
                GuardedItem loot = lootOf(monster);
                if (loot != null) {
                    entityRenderer.drawLoot(monster, facing, loot.getItemId(), camera.combined);
                }
                entityRenderer.drawMonster(monster, facing, hurt, camera.combined);
                entityRenderer.drawSweat(monster, camera.combined);
            }
        }
    }

    /** L'objet que ce voleur tient entre ses pinces, ou null. Il le lâche quand il est vaincu. */
    private GuardedItem lootOf(Monster monster) {
        if (!monster.isAlive() || !(monster.getMoveStrategy() instanceof FleeMoveStrategy)) {
            return null;
        }
        for (Entity entity : entities) {
            if (entity instanceof GuardedItem item && !item.isRevealed() && item.getGuardIds().contains(monster.getId())) {
                return item;
            }
        }
        return null;
    }

    @Override
    public void dispose() {
        entityRenderer.dispose();
        sight.dispose();
        wind.dispose();
        if (mapRenderer != null) {
            mapRenderer.dispose();
        }
    }
}
