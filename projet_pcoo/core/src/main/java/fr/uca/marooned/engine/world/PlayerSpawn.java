package fr.uca.marooned.engine.world;

/**
 * Représentation immuable d'un point d'apparition du joueur ({@code PlayerSpawn})
 * extrait du calque Tiled {@code Entities}.
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public final class PlayerSpawn {

    private final String spawnId;
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final int maxHp;
    private final float speed;

    /**
     * Construit un point d'apparition du joueur.
     *
     * @param spawnId identifiant du point d'apparition (ex. {@code "default"}, {@code "cave_entrance"})
     * @param x       abscisse du point d'apparition
     * @param y       ordonnée du point d'apparition
     * @param width   largeur associée au joueur
     * @param height  hauteur associée au joueur
     * @param maxHp   points de vie initiaux et maximums du joueur
     * @param speed   vitesse de déplacement de base du joueur
     */
    public PlayerSpawn(String spawnId,
                       float x,
                       float y,
                       float width,
                       float height,
                       int maxHp,
                       float speed) {
        if (spawnId == null || spawnId.trim().isEmpty()) {
            throw new IllegalArgumentException("L'identifiant spawnId ne peut pas être vide.");
        }
        if (maxHp <= 0) {
            throw new IllegalArgumentException("Les points de vie maxHp doivent être strictement positifs.");
        }
        if (speed < 0.0f) {
            throw new IllegalArgumentException("La vitesse speed doit être positive ou nulle.");
        }
        this.spawnId = spawnId;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.maxHp = maxHp;
        this.speed = speed;
    }

    /**
     * Retourne l'identifiant du point d'apparition.
     *
     * @return l'identifiant {@code spawnId}
     */
    public String getSpawnId() {
        return spawnId;
    }

    /**
     * Retourne l'abscisse du point d'apparition.
     *
     * @return la coordonnée X
     */
    public float getX() {
        return x;
    }

    /**
     * Retourne l'ordonnée du point d'apparition.
     *
     * @return la coordonnée Y
     */
    public float getY() {
        return y;
    }

    /**
     * Retourne la largeur définie sur l'objet {@code PlayerSpawn}.
     *
     * @return la largeur
     */
    public float getWidth() {
        return width;
    }

    /**
     * Retourne la hauteur définie sur l'objet {@code PlayerSpawn}.
     *
     * @return la hauteur
     */
    public float getHeight() {
        return height;
    }

    /**
     * Retourne les points de vie initiaux/maximums associés à ce spawn.
     *
     * @return le nombre de points de vie maximums
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Retourne la vitesse de déplacement de base associée à ce spawn.
     *
     * @return la vitesse de base
     */
    public float getSpeed() {
        return speed;
    }
}
