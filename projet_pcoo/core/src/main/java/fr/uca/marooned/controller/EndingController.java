package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.List;
import java.util.function.Function;

/** La fin du jeu : Barnaby rejoint le bateau, Edward monte à bord, puis ils partent. */
public class EndingController {
    private static final String GUIDE_ID = "barnaby"; // le PNJ qui mène au bateau
    private static final String BOAT_PATH = "boat"; // nom du trajet du bateau dans Tiled
    private static final float WALK_SPEED = 130; // en pixels par seconde
    private static final float BOAT_SPEED = 60;

    private final DialogueController dialogues;
    private List<Entity> entities; // tout ce qu'il y a sur la carte
    private Function<String, List<Vector2>> paths; // donne un trajet Tiled à partir de son nom
    private CollisionSystem collisions;
    private Boat boat; // le bateau de la carte, ou null s'il n'y en a pas
    private Cutscene cutscene; // la scène en cours ou terminée, null avant la fin du jeu

    public EndingController(DialogueController dialogues) {
        this.dialogues = dialogues;
    }

    /** À appeler à chaque changement de carte. */
    public void enterMap(List<Entity> entities, Function<String, List<Vector2>> paths,
                         CollisionSystem collisions) {
        this.entities = entities;
        this.paths = paths;
        this.collisions = collisions;
        this.boat = findBoat();
    }

    /** Appelée à chaque image : fait avancer la scène en cours, ou lance la suivante. */
    public void update(Player player, float delta) {
        if (boat == null) {
            return;
        }
        if (isPlaying()) {
            cutscene.update(delta);
            if (cutscene.isFinished()) {
                boat.setReady(true);
            }
        }
        if (cutscene == null && dialogues.isStoryFinished()) {
            startWalk();
        } else if (isOnBoard() && cutscene.getActor() != boat) {
            startDeparture(player);
        }
    }

    /** Vrai pendant qu'un personnage ou le bateau se déplace tout seul. */
    public boolean isPlaying() {
        return cutscene != null && !cutscene.isFinished();
    }

    public boolean isOnBoard() {
        return boat != null && boat.isBoarded();
    }

    /** Vrai quand le bateau a fini de partir. */
    public boolean isVictory() {
        return isOnBoard() && cutscene.getActor() == boat && cutscene.isFinished();
    }

    /** Obscurité de l'écran, de 0 à 1 : elle suit l'avancée du bateau. */
    public float getDarkness() {
        return isOnBoard() ? cutscene.getProgress() : 0;
    }

    /** Direction de marche d'un PNJ, nulle s'il ne joue pas dans la scène en cours. */
    public Vector2 getDirectionOf(NPC npc) {
        return isPlaying() && cutscene.getActor() == npc ? cutscene.getDirection() : Vector2.Zero;
    }

    /** Barnaby part vers le bateau, en suivant le trajet dessiné dans Tiled. */
    private void startWalk() {
        NPC guide = findGuide();
        cutscene = new Cutscene(guide, paths.apply(GUIDE_ID), WALK_SPEED);
        collisions.removeWall(CollisionSystem.boxOf(guide)); // il ne bloque plus son ancienne place
    }

    /** Edward s'installe dans le bateau, qui prend le large avec Barnaby. */
    private void startDeparture(Player player) {
        player.setPosition(boat.getX() + 41, boat.getY() + 20); // debout, à droite du mât
        cutscene = new Cutscene(boat, paths.apply(BOAT_PATH), BOAT_SPEED, player, findGuide());
    }

    private NPC findGuide() {
        for (Entity entity : entities) {
            if (entity instanceof NPC npc && npc.getNpcId().equals(GUIDE_ID)) {
                return npc;
            }
        }
        throw new IllegalStateException("PNJ absent de la carte : " + GUIDE_ID);
    }

    private Boat findBoat() {
        for (Entity entity : entities) {
            if (entity instanceof Boat found) {
                return found;
            }
        }
        return null;
    }
}
