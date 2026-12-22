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
}