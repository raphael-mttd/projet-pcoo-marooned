package fr.uca.marooned.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ModelContractTest {

    @Test
    public void doorUnlocksAndConsumesBoneKey() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        Door gate = new Door("d1", "fort_gate", 64f, 0f, 32f, 64f, true, "bone_key", true);

        assertFalse(gate.unlock(edward));
        assertTrue(gate.isLocked());

        edward.addItem("bone_key", 1);
        assertTrue(gate.unlock(edward));
        assertFalse(gate.isLocked());
        assertTrue(gate.isOpen());
        assertFalse(edward.hasItem("bone_key"));
    }

    @Test
    public void worldItemCollectsOnceIntoInventory() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        WorldItem coconut = new WorldItem("i1", "coconut", 3, false, 16f, 16f, 16f, 16f);

        assertTrue(coconut.canInteract(edward));
        coconut.interact(edward);

        assertTrue(coconut.isCollected());
        assertEquals(3, edward.getItemQuantity("coconut"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void invalidItemQuantityThrows() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        edward.addItem("coconut", 0);
    }

    @Test
    public void barnabyQuestTradesThreeCoconutsForKeyAndCutlass() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        NPC barnaby = new NPC("n1", "barnaby", "Barnaby", "barnaby_dlg", 10f, 0f, 32f, 32f, null);

        edward.addItem("coconut", 2);
        assertFalse(barnaby.tryCompleteBarnabyQuest(edward));
        assertFalse(barnaby.isQuestCompleted());

        edward.addItem("coconut", 1); // total = 3
        assertTrue(barnaby.tryCompleteBarnabyQuest(edward));
        assertEquals(0, edward.getItemQuantity("coconut"));
        assertTrue(edward.hasItem("bone_key"));
        assertTrue(edward.hasItem("cutlass"));
        assertTrue(barnaby.isQuestCompleted());

        // Pas de double validation
        edward.addItem("coconut", 3);
        assertFalse(barnaby.tryCompleteBarnabyQuest(edward));
    }

    @Test
    public void coconutHealsTwentyFiveHpUpToMax() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        edward.takeDamage(40); // hp = 60
        edward.addItem("coconut", 2);

        assertTrue(edward.useItem("coconut"));
        assertEquals(85, edward.getHp());
        assertEquals(1, edward.getItemQuantity("coconut"));

        assertTrue(edward.useItem("coconut"));
        assertEquals(100, edward.getHp()); // plafonné à maxHp
        assertEquals(0, edward.getItemQuantity("coconut"));
    }

    @Test
    public void edwardAttackAppliesCutlassBonusAndRange() {
        Player edward = new Player("p1", 0f, 0f, 32f, 32f, 100, 150f);
        Monster crabFar = new Monster("e1", "crab", 200f, 0f, 32f, 32f, 60, 60f, 10, null);
        Monster crabNear = new Monster("e2", "crab", 30f, 0f, 32f, 32f, 60, 60f, 10, null);

        assertEquals(Player.BASE_ATTACK_DAMAGE, edward.getAttackDamage());
        assertEquals(0, edward.attack(crabFar)); // hors portée (48)

        edward.addItem("cutlass", 1);
        assertEquals(Player.BASE_ATTACK_DAMAGE + Player.CUTLASS_DAMAGE_BONUS, edward.getAttackDamage());

        int dealt = edward.attack(crabNear);
        assertEquals(edward.getAttackDamage(), dealt);
        assertEquals(60 - dealt, crabNear.getHp());
    }

    @Test
    public void chaseMoveStrategyMovesTowardTargetWithinAggroRadius() {
        Player target = new Player("p1", 100f, 0f, 32f, 32f, 100, 150f);
        Monster chaser = new Monster("e1", "crab", 0f, 0f, 32f, 32f, 50, 50f, 10, null);

        ChaseMoveStrategy strategy = new ChaseMoveStrategy(150f);
        strategy.updatePosition(chaser, 1f);
        assertEquals(0f, chaser.getX(), 1e-4); // pas de cible -> ne bouge pas

        strategy.setTarget(target);
        strategy.updatePosition(chaser, 1f);
        assertEquals(50f, chaser.getX(), 1e-4);
        assertEquals(0f, chaser.getY(), 1e-4);
    }
}