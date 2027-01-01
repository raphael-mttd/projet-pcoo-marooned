package fr.uca.marooned.view;

import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Player;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DoorAnimationTest {
	private static final int LAST = 5;
	private final DoorAnimation animation = new DoorAnimation(LAST + 1);

	private Door door(boolean locked) {
		return new Door("1", "gate", 0, 0, 32, 64, locked, "", false);
	}

	@Test
	public void closedDoorStaysOnFirstFrame() {
		Door door = door(true);
		animation.getFrame(door, 10);
		assertEquals(0, animation.getFrame(door, 10));
	}

	@Test
	public void doorOpensLittleByLittle() {
		Door door = new Door("1", "gate", 0, 0, 32, 64, true, "key", false);
		animation.getFrame(door, 0.1f); // vue fermée
		Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
		player.addItem("key", 1);
		door.interact(player);

		int middle = animation.getFrame(door, DoorAnimation.DURATION / 2);
		assertTrue(middle > 0 && middle < LAST);
		assertEquals(LAST, animation.getFrame(door, DoorAnimation.DURATION));
		assertEquals(LAST, animation.getFrame(door, 1)); // elle reste ouverte
	}

	@Test
	public void doorAlreadyOpenIsNotAnimated() {
		assertEquals(LAST, animation.getFrame(door(false), 0.01f));
	}
}
