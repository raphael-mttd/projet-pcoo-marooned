package fr.uca.marooned.engine.world;

/**
 * Représentation immuable d'une zone de collision rectangulaire extraite du
 * calque Tiled {@code Collisions}.
 * <p>
 * Cette classe utilise uniquement des types Java standards afin de préserver
 * l'indépendance du moteur vis-à-vis de la couche graphique LibGDX.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public final class CollisionZone {

    private final String name;
    private final float x;
    private final float y;
    private final float width;
    private final float height;

    /**
     * Construit une zone de collision rectangulaire.
     *
     * @param name   nom optionnel de la zone dans Tiled (peut être vide ou {@code null})
     * @param x      abscisse du coin inférieur gauche de la zone
     * @param y      ordonnée du coin inférieur gauche de la zone
     * @param width  largeur de la zone (doit être positive ou nulle)
     * @param height hauteur de la zone (doit être positive ou nulle)
     */
    public CollisionZone(String name, float x, float y, float width, float height) {
        if (width < 0.0f || height < 0.0f) {
            throw new IllegalArgumentException(
                    "Les dimensions d'une zone de collision doivent être positives ou nulles.");
        }
        this.name = name != null ? name : "";
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    /**
     * Retourne le nom de la zone de collision tel que défini dans Tiled.
     *
     * @return le nom de la zone (chaîne vide si non renseigné)
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne l'abscisse de la zone de collision.
     *
     * @return la coordonnée X
     */
    public float getX() {
        return x;
    }

    /**
     * Retourne l'ordonnée de la zone de collision.
     *
     * @return la coordonnée Y
     */
    public float getY() {
        return y;
    }

    /**
     * Retourne la largeur de la zone de collision.
     *
     * @return la largeur en unités monde/pixels
     */
    public float getWidth() {
        return width;
    }

    /**
     * Retourne la hauteur de la zone de collision.
     *
     * @return la hauteur en unités monde/pixels
     */
    public float getHeight() {
        return height;
    }
}
