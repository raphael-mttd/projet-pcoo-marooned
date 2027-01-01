package fr.uca.marooned.view;

import com.badlogic.gdx.math.Vector2;

/** Côté vers lequel regarde un personnage, parmi 8. Une planche de sprites a 5 lignes, de haut en bas : face,
 * trois quarts, profil, trois quarts dos et dos, toutes tournées vers la droite. À gauche, l'image est retournée. */
public record Facing(int row, boolean flipped) {
    public static final Facing DOWN = new Facing(0, false);
    // La ligne pour chaque huitième de tour : droite, haut-droite, haut, haut-gauche, gauche, bas-gauche, bas, bas-droite
    private static final int[] ROWS = {2, 3, 4, 3, 2, 1, 0, 1};

    /** Le côté le plus proche de cette direction. */
    public static Facing of(Vector2 direction) {
        int eighth = Math.round(direction.angleDeg() / 45) % ROWS.length;
        return new Facing(ROWS[eighth], eighth >= 3 && eighth <= 5);
    }
}
