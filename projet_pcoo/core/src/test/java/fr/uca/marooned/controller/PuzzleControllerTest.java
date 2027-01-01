package fr.uca.marooned.controller;

import fr.uca.marooned.controller.PuzzleController.Light;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PressurePlate;
import fr.uca.marooned.model.PressurePlate.Symbol;
import fr.uca.marooned.model.PuzzleGate;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class PuzzleControllerTest {
    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final PressurePlate moon = plate(Symbol.MOON, 3, 100);
    private final PressurePlate sun = plate(Symbol.SUN, 1, 200);
    private final PressurePlate wave = plate(Symbol.WAVE, 2, 300);
    private final PuzzleGate gate = new PuzzleGate("g", 500, 100, 32, 32);
    private final List<Entity> map = List.of(moon, sun, wave, gate);
    private final PuzzleController puzzle = new PuzzleController();

    @Before
    public void setUp() {
        puzzle.enterMap(map);
    }

    @Test
    public void rightOrderOpensTheGate() {
        walkOn(sun);
        assertEquals(Light.ON, puzzle.getLight(sun));
        assertEquals(Light.OFF, puzzle.getLight(wave));
        walkOn(wave);
        assertFalse(gate.isOpen());
        walkOn(moon);
        assertTrue(gate.isOpen());
        assertEquals(Light.SOLVED, puzzle.getLight(sun));
        assertSame(gate, puzzle.consumeOpenedGate());
        assertNull(puzzle.consumeOpenedGate());
    }

    @Test
    public void mistakeTurnsEverythingOff() {
        walkOn(sun);
        walkOn(moon); // il fallait la vague
        assertEquals(Light.WRONG, puzzle.getLight(sun));
        puzzle.update(player, 1);
        assertEquals(Light.OFF, puzzle.getLight(sun));
        walkOn(wave);
        walkOn(moon);
        assertFalse(gate.isOpen()); // il faut tout recommencer
    }

    @Test
    public void walkingAgainOnALitPlateChangesNothing() {
        walkOn(sun);
        walkOn(wave);
        walkOn(sun);
        walkOn(moon);
        assertTrue(gate.isOpen());
    }

    @Test
    public void standingStillCountsOnlyOnce() {
        walkOn(moon);
        puzzle.update(player, 1);
        puzzle.update(player, 0.1f);
        assertEquals(Light.OFF, puzzle.getLight(moon)); // l'erreur n'est pas répétée
    }

    @Test
    public void solvedPuzzleStaysSolvedWhenComingBack() {
        gate.open();
        puzzle.enterMap(map);
        walkOn(moon);
        assertEquals(Light.SOLVED, puzzle.getLight(moon));
    }

    @Test
    public void mapWithoutPuzzleWorks() {
        puzzle.enterMap(List.of());
        puzzle.update(player, 0.1f);
        assertNull(puzzle.consumeOpenedGate());
    }

    @Test(expected = IllegalStateException.class)
    public void missingNumberIsReported() {
        puzzle.enterMap(List.of(sun, moon, gate));
    }

    @Test(expected = IllegalStateException.class)
    public void missingGateIsReported() {
        puzzle.enterMap(List.of(sun, wave, moon));
    }

    /** Edward marche sur la dalle, puis en redescend. */
    private void walkOn(PressurePlate plate) {
        player.setPosition(plate.getX() + 8, plate.getY() + 8);
        puzzle.update(player, 0.1f);
        player.setPosition(0, 0);
        puzzle.update(player, 0.1f);
    }

    private PressurePlate plate(Symbol symbol, int order, float x) {
        return new PressurePlate("p" + order, symbol, order, x, 100, 32, 32);
    }
}
