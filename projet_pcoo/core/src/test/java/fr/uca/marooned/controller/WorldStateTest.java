package fr.uca.marooned.controller;

import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.model.WorldItem;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class WorldStateTest {
    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final SampleMap before = new SampleMap(); // la carte pendant la partie
    private final SampleMap after = new SampleMap(); // la même, rechargée après la mort

    @Test
    public void whatWasDoneBeforeTheCampfireIsKept() {
        player.addItem("coconut", 3);
        before.item.interact(player);
        before.barnaby.interact(player); // donne la clé
        before.door.interact(player);
        before.monster.takeDamage(30);

        new WorldState(before.entities()).applyTo(after.entities());
        assertTrue(after.item.isCollected());
        assertTrue(after.barnaby.isQuestCompleted());
        assertTrue(after.door.isOpen());
        assertFalse(after.monster.isAlive());
    }

    @Test
    public void guardedItemAlreadyTakenStaysTaken() {
        GuardedItem taken = new GuardedItem("9", "ship_sail", List.of(), false, 0, 0, 16, 16);
        taken.reveal();
        taken.interact(player);
        GuardedItem reloaded = new GuardedItem("9", "ship_sail", List.of(), false, 0, 0, 16, 16);
        new WorldState(List.of(taken)).applyTo(List.of(reloaded));
        assertTrue(reloaded.isCollected());
    }

    @Test
    public void solvedPuzzleStaysSolved() {
        PuzzleGate opened = new PuzzleGate("9", 0, 0, 32, 32);
        opened.open();
        PuzzleGate reloaded = new PuzzleGate("9", 0, 0, 32, 32);
        new WorldState(List.of(opened)).applyTo(List.of(reloaded));
        assertTrue(reloaded.isOpen());
    }

    @Test
    public void whatWasDoneAfterTheCampfireIsUndone() {
        WorldState state = new WorldState(before.entities());
        before.item.interact(player);
        before.monster.takeDamage(30);

        state.applyTo(after.entities());
        assertFalse(after.item.isCollected());
        assertFalse(after.barnaby.isQuestCompleted());
        assertFalse(after.door.isOpen());
        assertEquals(30, after.monster.getHp());
    }

    @Test
    public void woundedMonsterKeepsItsHealthButGoesBackToItsStart() {
        before.monster.takeDamage(10);
        before.monster.setPosition(300, 300);
        new WorldState(before.entities()).applyTo(after.entities());
        assertEquals(20, after.monster.getHp());
        assertEquals(50, after.monster.getX(), 0);
    }

    /** Une petite carte avec un élément de chaque sorte. */
    private static class SampleMap {
        final WorldItem item = new WorldItem("1", "ship_sail", 1, false, 0, 0, 16, 16);
        final Door door = new Door("2", "gate", 0, 0, 32, 64, true, "bone_key", true);
        final NPC barnaby = new NPC("3", "barnaby", "Barnaby", "barnaby", 0, 0, 16, 24, null);
        final Monster monster = new Monster("4", "giant_crab", 50, 0, 24, 16, 30, 50, 15, null);

        List<Entity> entities() {
            return List.of(item, door, barnaby, monster);
        }
    }
}
