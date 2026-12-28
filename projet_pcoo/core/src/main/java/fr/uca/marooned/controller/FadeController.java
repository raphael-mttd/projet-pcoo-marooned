package fr.uca.marooned.controller;

/** Fondu de l'écran : le jeu sort du noir quand Edward apparaît, et y retourne quand il meurt. */
public class FadeController {
    private static final float DURATION = 0.8f; // durée d'un fondu, en secondes

    private boolean toBlack; // vrai si l'écran s'assombrit, faux s'il s'éclaircit
    private float time; // temps écoulé depuis le début du fondu

    /** Appelée à chaque image. Le chargement de la carte rend la première très longue : on la limite. */
    public void update(float delta) {
        time = Math.min(time + Math.min(delta, 1 / 30f), DURATION);
    }

    /** Commence à assombrir l'écran. Sans effet si c'est déjà en cours. */
    public void startFadeOut() {
        if (!toBlack) {
            toBlack = true;
            time = 0;
        }
    }

    /** Vrai quand l'écran est devenu entièrement noir. */
    public boolean isFadeOutFinished() {
        return toBlack && time >= DURATION;
    }

    /** Obscurité de l'écran, de 0 (normal) à 1 (noir). */
    public float getDarkness() {
        float progress = time / DURATION;
        return toBlack ? progress : 1 - progress;
    }
}
