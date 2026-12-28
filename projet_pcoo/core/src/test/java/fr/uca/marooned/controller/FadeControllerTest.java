package fr.uca.marooned.controller;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FadeControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final FadeController fade = new FadeController();

    @Test
    public void gameComesOutOfTheDark() {
        assertEquals(1, fade.getDarkness(), 0);
        run(24); // 0,4 seconde : la moitié
        assertEquals(0.5f, fade.getDarkness(), 0.01f);
        run(60);
        assertEquals(0, fade.getDarkness(), 0);
        assertFalse(fade.isFadeOutFinished());
    }

    @Test
    public void screenTurnsBlackAfterDeath() {
        run(60);
        fade.startFadeOut();
        run(24);
        fade.startFadeOut(); // rappelée à chaque image, elle ne recommence pas le fondu
        assertEquals(0.5f, fade.getDarkness(), 0.01f);
        assertFalse(fade.isFadeOutFinished());
        run(30);
        assertEquals(1, fade.getDarkness(), 0);
        assertTrue(fade.isFadeOutFinished());
    }

    @Test
    public void slowFirstFrameDoesNotSkipTheFade() {
        fade.update(2); // chargement de la carte
        assertTrue(fade.getDarkness() > 0.9f);
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            fade.update(FRAME);
        }
    }
}
