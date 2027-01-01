package fr.uca.marooned.view;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class ScreenShakeTest {
    private static final float EPSILON = 0.001f;
    private final ScreenShake shake = new ScreenShake();

    @Test
    public void screenIsStillBeforeTheShake() {
        shake.update(0.1f);
        assertEquals(0, shake.getOffset(), EPSILON);
    }

    @Test
    public void shakesThenStops() {
        shake.start();
        assertNotEquals(0, shake.getOffset(), EPSILON);
        shake.update(ScreenShake.DURATION);
        assertEquals(0, shake.getOffset(), EPSILON);
    }
}
