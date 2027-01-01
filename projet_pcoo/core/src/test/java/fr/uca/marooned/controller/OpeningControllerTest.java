package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.physics.CollisionSystem;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class OpeningControllerTest {
    private static final float EPSILON = 0.001f;
    private final PuzzleGate gate = new PuzzleGate("1", 200, 200, 32, 32);
    private final Door door = new Door("2", "gate", 400, 200, 32, 64, false, "", false);
    private final OpeningController openings = new OpeningController();
    private CollisionSystem collisions;

    @Before
    public void setUp() {
        collisions = new CollisionSystem(List.of(CollisionSystem.boxOf(gate), CollisionSystem.boxOf(door)), 1000, 1000);
        openings.enterMap(List.of(gate), collisions);
    }

    /** Vrai si on peut se tenir là sans toucher d'obstacle. */
    private boolean isFree(float x, float y) {
        Rectangle box = new Rectangle(x, y, 15, 24);
        Rectangle resolved = new Rectangle(box);
        collisions.resolve(resolved);
        return resolved.equals(box);
    }

    @Test
    public void gateBlocksUntilItIsFullyOpen() {
        openings.start(gate);
        openings.update(OpeningController.DURATION / 2);
        assertEquals(0.5f, openings.getProgress(gate, true), EPSILON);
        assertFalse(isFree(208, 204));

        openings.update(OpeningController.DURATION);
        assertEquals(1, openings.getProgress(gate, true), EPSILON);
        assertTrue(isFree(208, 204));
    }

    @Test
    public void openDoorLetsPassBelowItsPanelOnly() {
        openings.start(door);
        openings.update(OpeningController.DURATION);
        assertTrue(isFree(420, 210)); // le passage
        assertFalse(isFree(440, 240)); // le panneau ouvert
    }

    @Test
    public void collisionsFollowTheDoorWhileItTurns() {
        assertFalse(isFree(404, 200)); // fermée
        assertTrue(isFree(450, 205));

        openings.start(door);
        openings.update(OpeningController.DURATION / 2);
        assertTrue(isFree(404, 200)); // le panneau n'est plus là...
        assertFalse(isFree(450, 205)); // ... il est ici

        openings.update(OpeningController.DURATION);
        assertTrue(isFree(450, 205)); // et il a fini plus haut
    }

    @Test
    public void doorAlreadyOpenKeepsItsPanel() {
        collisions = new CollisionSystem(List.of(), 1000, 1000);
        openings.enterMap(List.of(door), collisions);
        assertEquals(1, openings.getProgress(door, true), EPSILON);
        assertFalse(isFree(440, 240));
    }

    @Test
    public void closedPassageDoesNotMove() {
        openings.update(10);
        assertEquals(0, openings.getProgress(gate, false), EPSILON);
    }
}
