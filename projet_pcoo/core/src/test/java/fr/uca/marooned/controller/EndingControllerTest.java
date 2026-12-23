package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class EndingControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image
    private static final float DELTA = 0.01f; // écart toléré entre deux float

    private final Player player = new Player("edward", 300, 300, 16, 24, 100, 150);
    private final NPC barnaby = new NPC("n1", "barnaby", "Barnaby", "barnaby", 200, 100, 20, 24, null);
    private final Boat boat = new Boat("b1", 60, 100, 64, 32);
    private final CollisionSystem collisions = new CollisionSystem(
            List.of(CollisionSystem.boxOf(barnaby)), 400, 400);
    private final DialogueController dialogues = new DialogueController(Map.of("barnaby",
            new NpcDialogue("barnaby", "Barnaby", "", List.of(
                    new DialogueSequence("quest_complete", List.of("Partons !"), null, List.of())))),
            new FakeDialogView());
    // Les trajets partent du milieu bas : (210, 100) pour Barnaby, (92, 100) pour le bateau
    private final Map<String, List<Vector2>> paths = Map.of(
            "barnaby", List.of(new Vector2(145, 100)),
            "boat", List.of(new Vector2(32, 100)));
    private final EndingController ending = new EndingController(dialogues);

    @Before
    public void setUp() {
        enterMap(barnaby, boat);
    }

    @Test
    public void nothingHappensBeforeTheEndOfTheStory() {
        run(60);
        assertFalse(ending.isPlaying());
        assertFalse(boat.canInteract(player)); // le bateau n'est pas prêt
        assertEquals(200, barnaby.getX(), 0);
    }

    @Test
    public void barnabyWaitsForTheLastLineToBeRead() {
        dialogues.talkTo(barnaby, player);
        run(60);
        assertFalse(ending.isPlaying());
        dialogues.advance();
        run(1);
        assertTrue(ending.isPlaying());
    }

    @Test
    public void barnabyWalksToTheBoatWhichBecomesReady() {
        finishStory();
        run(2);
        assertEquals(-1, ending.getDirectionOf(barnaby).x, DELTA);
        assertFalse(boat.canInteract(player));
        run(60);
        assertFalse(ending.isPlaying());
        assertEquals(135, barnaby.getX(), DELTA);
        assertTrue(ending.getDirectionOf(barnaby).isZero());
        assertTrue(boat.canInteract(player));
    }

    @Test
    public void barnabyNoLongerBlocksHisOldPlace() {
        Rectangle box = new Rectangle(205, 100, 16, 24);
        collisions.resolve(box);
        assertTrue(box.x != 205 || box.y != 100); // repoussée : la place est prise
        finishStory();
        run(1);
        box.setPosition(205, 100);
        collisions.resolve(box);
        assertEquals(205, box.x, 0);
        assertEquals(100, box.y, 0);
    }

    @Test
    public void boatLeavesWithEdwardAndBarnabyThenTheGameIsWon() {
        finishStory();
        run(62);
        assertEquals(0, ending.getDarkness(), 0);
        boat.interact(player);
        assertTrue(ending.isOnBoard());
        assertFalse(ending.isVictory());

        run(31); // une image pour embarquer, puis 30 pixels sur les 60 du trajet
        assertEquals(0.5f, ending.getDarkness(), DELTA);
        assertFalse(ending.isVictory());

        run(60);
        assertTrue(ending.isVictory());
        assertEquals(1, ending.getDarkness(), DELTA);
        assertEquals(0, boat.getX(), DELTA);
        assertEquals(41, player.getX(), DELTA); // toujours à la même place dans le bateau
        assertEquals(75, barnaby.getX(), DELTA); // 60 pixels plus loin, comme le bateau
    }

    @Test
    public void mapWithoutBoatHasNoEnding() {
        enterMap(barnaby);
        finishStory();
        run(60);
        assertFalse(ending.isPlaying());
        assertFalse(ending.isOnBoard());
        assertFalse(ending.isVictory());
    }

    private void enterMap(Entity... entities) {
        ending.enterMap(List.of(entities), paths::get, collisions);
    }

    /** Lit la dernière conversation du jeu jusqu'au bout. */
    private void finishStory() {
        dialogues.talkTo(barnaby, player);
        dialogues.advance();
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            ending.update(player, FRAME);
        }
    }
}
