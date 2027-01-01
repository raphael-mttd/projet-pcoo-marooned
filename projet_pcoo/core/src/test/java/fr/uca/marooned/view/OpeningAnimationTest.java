package fr.uca.marooned.view;

import fr.uca.marooned.model.PuzzleGate;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class OpeningAnimationTest {
	private static final float EPSILON = 0.001f;
	private final OpeningAnimation animation = new OpeningAnimation();
	private final PuzzleGate gate = new PuzzleGate("1", 0, 0, 32, 32);

	@Test
	public void closedPassageDoesNotMove() {
		animation.getProgress(gate, false, 10);
		assertEquals(0, animation.getProgress(gate, false, 10), EPSILON);
	}

	@Test
	public void passageOpensLittleByLittle() {
		animation.getProgress(gate, false, 0.1f); // vu fermé
		assertEquals(0.5f, animation.getProgress(gate, true, OpeningAnimation.DURATION / 2), EPSILON);
		assertEquals(1, animation.getProgress(gate, true, OpeningAnimation.DURATION), EPSILON);
		assertEquals(1, animation.getProgress(gate, true, 1), EPSILON); // il reste ouvert
	}

	@Test
	public void passageAlreadyOpenIsNotAnimated() {
		assertEquals(1, animation.getProgress(gate, true, 0.01f), EPSILON);
	}
}
