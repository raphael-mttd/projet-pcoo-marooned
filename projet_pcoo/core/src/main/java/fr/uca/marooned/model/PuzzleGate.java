package fr.uca.marooned.model;

/** Grille qui bloque le passage jusqu'à ce que l'énigme de la carte soit résolue. */
public class PuzzleGate extends Entity {
    private boolean open;

    public PuzzleGate(String id, float x, float y, float width, float height) {
        super(id, "PuzzleGate", x, y, width, height);
    }

    @Override
    public void update(float delta) {
        // Une grille ne bouge pas
    }

    /** Ouvre la grille, pour de bon. */
    public void open() {
        open = true;
    }

    public boolean isOpen() { return open; }
}
