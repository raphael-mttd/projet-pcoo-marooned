package fr.uca.marooned.controller;

import com.badlogic.gdx.Input.Keys;
import fr.uca.marooned.controller.PauseController.Choice;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class PauseControllerTest {
    private final PauseController pause = new PauseController();

    @Before
    public void openMenu() {
        pause.open();
    }

    @Test
    public void menuOpensAndCloses() {
        assertTrue(pause.isOpen());
        pause.close();
        assertFalse(pause.isOpen());
    }

    @Test
    public void arrowsMoveThroughTheChoicesAndLoop() {
        assertEquals(Choice.RESUME, pause.getSelected());
        pause.keyDown(Keys.DOWN);
        assertEquals(Choice.RESTART, pause.getSelected());
        pause.keyDown(Keys.DOWN);
        pause.keyDown(Keys.DOWN); // après le dernier, retour au premier
        assertEquals(Choice.RESUME, pause.getSelected());
        pause.keyDown(Keys.UP); // avant le premier, le dernier
        assertEquals(Choice.QUIT, pause.getSelected());
    }

    @Test
    public void enterConfirmsTheSelectedChoiceOnce() {
        pause.keyDown(Keys.DOWN);
        assertNull(pause.consumeChoice()); // choisi, mais pas encore validé
        pause.keyDown(Keys.ENTER);
        assertEquals(Choice.RESTART, pause.consumeChoice());
        assertNull(pause.consumeChoice());
    }

    @Test
    public void escapeAlwaysResumes() {
        pause.keyDown(Keys.UP); // « Quitter » est surligné
        pause.keyDown(Keys.ESCAPE);
        assertEquals(Choice.RESUME, pause.consumeChoice());
    }

    @Test
    public void reopeningForgetsThePreviousSelection() {
        pause.keyDown(Keys.DOWN);
        pause.keyDown(Keys.ENTER);
        pause.open();
        assertEquals(Choice.RESUME, pause.getSelected());
        assertNull(pause.consumeChoice());
    }
}
