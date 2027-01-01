package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.EscapeRope;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class RewardControllerTest {
    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final Monster first = skeleton("53");
    private final Monster second = skeleton("54");
    private final Monster other = skeleton("60"); // ne garde rien
    private final GuardedItem sail = new GuardedItem("51", "ship_sail", List.of("53", "54"), false, 0, 0, 16, 16);
    private final List<Entity> map = List.of(sail, first, second, other);
    private final RewardController rewards = new RewardController();

    @Before
    public void setUp() {
        rewards.enterMap(map);
    }

    @Test
    public void hiddenItemCannotBePickedUp() {
        rewards.update(1);
        assertFalse(sail.isRevealed());
        assertFalse(sail.canInteract(player));
        sail.interact(player);
        assertFalse(player.hasItem("ship_sail"));
    }

    @Test
    public void allGuardsMustBeDefeated() {
        first.takeDamage(60);
        rewards.update(0.1f);
        assertFalse(sail.isRevealed());
        second.takeDamage(60);
        rewards.update(0.1f);
        assertTrue(sail.isRevealed()); // l'autre monstre est encore en vie, mais ne compte pas
        sail.interact(player);
        assertTrue(player.hasItem("ship_sail"));
    }

    @Test
    public void itemAppearsLittleByLittle() {
        defeatGuards();
        rewards.update(0.1f);
        assertEquals(0, rewards.getProgress(sail), 0);
        rewards.update(0.3f);
        assertEquals(0.5f, rewards.getProgress(sail), 0.01f);
        rewards.update(1);
        assertEquals(1, rewards.getProgress(sail), 0);
    }

    @Test
    public void wonItemIsThereAtOnceWhenComingBack() {
        defeatGuards();
        rewards.enterMap(map);
        assertTrue(sail.isRevealed());
        assertEquals(1, rewards.getProgress(sail), 0);
    }

    @Test(expected = IllegalStateException.class)
    public void unknownGuardIsReportedAsSoonAsTheMapOpens() {
        rewards.enterMap(List.of(sail, first)); // le monstre 54 n'existe pas
    }

    @Test
    public void droppedItemFallsWhereItsGuardDied() {
        GuardedItem compass = new GuardedItem("61", "ship_compass", List.of("60"), true, 0, 0, 15, 16);
        rewards.enterMap(List.of(compass, other));
        other.setPosition(300, 200);
        other.takeDamage(60);
        rewards.update(0.1f);
        assertEquals(300, compass.getX(), 0);
        assertEquals(200, compass.getY(), 0);

        other.setPosition(0, 0);
        rewards.update(0.1f);
        assertEquals(300, compass.getX(), 0); // une fois tombé, il ne bouge plus
    }

    @Test
    public void ropeCanOnlyBeUsedOnceItsGuardIsDefeated() {
        EscapeRope rope = new EscapeRope("4", "maps/outside.tmx", "from_cave", List.of("60"), 0, 0, 16, 16);
        rewards.enterMap(List.of(rope, other));
        rewards.update(1);
        assertFalse(rope.canInteract(player)); // sinon elle servirait à fuir le combat
        other.takeDamage(60);
        rewards.update(0.1f);
        assertTrue(rope.canInteract(player));
        assertEquals(0, rewards.getProgress(rope), 0); // elle descend du plafond
        assertTrue(rope.isRequiresInteraction());
    }

    @Test
    public void otherItemsStayWhereTiledPutThem() {
        first.setPosition(300, 200);
        defeatGuards();
        rewards.update(0.1f);
        assertEquals(0, sail.getX(), 0);
    }

    private void defeatGuards() {
        first.takeDamage(60);
        second.takeDamage(60);
    }

    private Monster skeleton(String id) {
        return new Monster(id, "skeleton", 100, 100, 15, 24, 60, 60, 20, null);
    }
}
