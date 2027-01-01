package fr.uca.marooned.controller;

import fr.uca.marooned.model.Player;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class HealControllerTest {
    private final FakeDialogView view = new FakeDialogView();
    private final HealController heal = new HealController(new DialogueController(Map.of(), view));
    private final Player player = new Player("edward", 0, 0, 16, 24, 100, 120);

    @Test
    public void coconutHealsAfterTheTrade() {
        player.addItem("cutlass", 1);
        player.addItem("coconut", 1);
        player.takeDamage(40);
        heal.eatCoconut(player);
        assertEquals(85, player.getHp());
        assertFalse(player.hasItem("coconut"));
    }

    @Test
    public void onlyOneCoconutCanBeEatenBeforeTheTrade() {
        player.addItem("coconut", 1);
        player.takeDamage(60);
        heal.eatCoconut(player);
        assertEquals(65, player.getHp());
        assertFalse(view.isOpen());

        player.addItem("coconut", 3);
        heal.eatCoconut(player); // Barnaby en a besoin
        assertEquals(65, player.getHp());
        assertEquals(3, player.getItemQuantity("coconut"));
        assertEquals("Je devrais peut-être les garder...", view.getLine());

        view.advance(); // ferme le message
        player.addItem("cutlass", 1); // l'échange est fait
        heal.eatCoconut(player);
        assertEquals(90, player.getHp());
    }

    @Test
    public void coconutsBeyondTheThreeForBarnabyCanBeEaten() {
        player.addItem("coconut", 6);
        player.takeDamage(99);
        for (int i = 0; i < 4; i++) {
            heal.eatCoconut(player); // la quatrième fois, il n'en reste que 3
        }
        assertEquals(3, player.getItemQuantity("coconut"));
        assertEquals(76, player.getHp());
        assertTrue(view.isOpen());
    }

    @Test
    public void healEffectShowsTheRealAmountThenStops() {
        assertFalse(heal.isGlowing());
        assertEquals(1, heal.getProgress(), 0.001f); // rien à afficher
        player.addItem("coconut", 1);
        player.takeDamage(10);
        heal.eatCoconut(player);
        assertTrue(heal.isGlowing());
        assertEquals(10, heal.getLastHeal()); // la vie ne dépasse pas son maximum
        heal.update(0.5f);
        assertFalse(heal.isGlowing());
        assertTrue(heal.getProgress() < 1);
        heal.update(0.5f);
        assertEquals(1, heal.getProgress(), 0.001f);
    }

    @Test
    public void restoredGameRemembersEatenCoconuts() {
        player.addItem("coconut", 2);
        player.takeDamage(60);
        heal.restore(1); // une noix déjà mangée avant le feu de camp
        heal.eatCoconut(player);
        assertEquals(40, player.getHp());
        assertEquals(1, heal.getEaten());
    }

    @Test
    public void nothingIsEatenWithFullHealth() {
        player.addItem("cutlass", 1);
        player.addItem("coconut", 1);
        heal.eatCoconut(player);
        assertEquals(1, player.getItemQuantity("coconut"));
        assertFalse(view.isOpen());
    }

    @Test
    public void nothingHappensWithoutCoconut() {
        player.takeDamage(40);
        heal.eatCoconut(player);
        assertEquals(60, player.getHp());
        assertFalse(view.isOpen());
    }
}
