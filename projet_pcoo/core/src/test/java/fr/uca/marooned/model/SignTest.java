package fr.uca.marooned.model;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class SignTest {
    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final Sign sign = new Sign("s1", "Attention aux crabes", 0, 0, 24, 16);

    @Test
    public void signGivesItsTextAndPrompt() {
        assertEquals("Attention aux crabes", sign.getText());
        assertEquals("Lire le panneau", sign.getInteractionPrompt());
    }

    @Test
    public void signCanBeReadAgain() {
        sign.interact(player);
        assertTrue(sign.canInteract(player));
        assertFalse(sign.canInteract(null));
    }
}
