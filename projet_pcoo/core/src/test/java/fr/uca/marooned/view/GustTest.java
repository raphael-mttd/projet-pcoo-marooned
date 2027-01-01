package fr.uca.marooned.view;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GustTest {
	private static final float EPSILON = 0.001f;
	private final Gust gust = new Gust(10, 20, 300, false);

	@Test
	public void trailMovesForward() {
		assertEquals(0, gust.getStrength(50), EPSILON);
		gust.update(0.6f); // la tête est à 192 pixels, le point 50 à 100 pixels
		assertTrue(gust.getStrength(50) > 0);
		assertEquals(0, gust.getStrength(100), EPSILON); // pas encore atteint
		assertEquals(0, gust.getStrength(0), EPSILON); // déjà passé
	}

	@Test
	public void disappearsAtTheEnd() {
		gust.update(1);
		assertFalse(gust.isOver());
		gust.update(1);
		assertTrue(gust.isOver());
	}

	@Test
	public void loopMakesTheLineLongerButEndsAtTheSamePlace() {
		Gust looping = new Gust(10, 20, 300, true);
		int last = gust.getPath().size() - 1;
		int loopingLast = looping.getPath().size() - 1;
		assertTrue(loopingLast > last);
		assertEquals(0, gust.getPath().get(last).dst(looping.getPath().get(loopingLast)), 1);
	}
}
