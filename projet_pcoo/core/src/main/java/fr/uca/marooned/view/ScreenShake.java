package fr.uca.marooned.view;

import com.badlogic.gdx.math.MathUtils;

/** Secousse de l'écran, de plus en plus faible : la caméra monte et descend très vite. */
public class ScreenShake {
    static final float DURATION = 0.7f; // en secondes, à peu près le temps que la grille remonte
    static final float STRENGTH = 4; // en pixels, au début
    private static final float SPEED = 55;

    private float time = DURATION; // temps depuis le début de la secousse

    public void start() {
        time = 0;
    }

    public void update(float delta) {
        time = Math.min(time + delta, DURATION);
    }

    /** Décalage vertical de la caméra, en pixels. 0 quand la secousse est finie. */
    public float getOffset() {
        return STRENGTH * (1 - time / DURATION) * MathUtils.cos(time * SPEED);
    }
}
