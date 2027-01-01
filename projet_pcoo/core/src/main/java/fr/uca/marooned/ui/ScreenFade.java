package fr.uca.marooned.ui;

/** Voile noir par-dessus tout l'écran, pour un fondu. */
public class ScreenFade extends ScreenOverlay {
    /** Dessine le voile : 0 = invisible, 1 = tout noir. */
    public void render(float opacity) {
        drawShade(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT, opacity);
    }
}
