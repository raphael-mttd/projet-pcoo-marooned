package fr.uca.marooned.engine.world;

/**
 * Représentation immuable des métadonnées dimensionnelles d'une carte Tiled.
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public final class MapMetadata {

    private final int widthInTiles;
    private final int heightInTiles;
    private final int tileWidth;
    private final int tileHeight;

    /**
     * Construit les métadonnées d'une carte Tiled.
     *
     * @param widthInTiles  largeur de la carte en nombre de tuiles (strictement positif)
     * @param heightInTiles hauteur de la carte en nombre de tuiles (strictement positif)
     * @param tileWidth     largeur d'une tuile en pixels (strictement positif)
     * @param tileHeight    hauteur d'une tuile en pixels (strictement positif)
     */
    public MapMetadata(int widthInTiles, int heightInTiles, int tileWidth, int tileHeight) {
        if (widthInTiles <= 0 || heightInTiles <= 0 || tileWidth <= 0 || tileHeight <= 0) {
            throw new IllegalArgumentException(
                    "Les dimensions de la carte et des tuiles doivent être strictement positives.");
        }
        this.widthInTiles = widthInTiles;
        this.heightInTiles = heightInTiles;
        this.tileWidth = tileWidth;
        this.tileHeight = tileHeight;
    }

    /**
     * Retourne la largeur de la carte en nombre de tuiles.
     *
     * @return le nombre de tuiles en largeur
     */
    public int getWidthInTiles() {
        return widthInTiles;
    }

    /**
     * Retourne la hauteur de la carte en nombre de tuiles.
     *
     * @return le nombre de tuiles en hauteur
     */
    public int getHeightInTiles() {
        return heightInTiles;
    }

    /**
     * Retourne la largeur d'une tuile en pixels.
     *
     * @return la largeur d'une tuile
     */
    public int getTileWidth() {
        return tileWidth;
    }

    /**
     * Retourne la hauteur d'une tuile en pixels.
     *
     * @return la hauteur d'une tuile
     */
    public int getTileHeight() {
        return tileHeight;
    }

    /**
     * Calcule la largeur totale de la carte en pixels.
     *
     * @return la largeur totale en pixels
     */
    public int getWorldWidthInPixels() {
        return widthInTiles * tileWidth;
    }

    /**
     * Calcule la hauteur totale de la carte en pixels.
     *
     * @return la hauteur totale en pixels
     */
    public int getWorldHeightInPixels() {
        return heightInTiles * tileHeight;
    }
}
