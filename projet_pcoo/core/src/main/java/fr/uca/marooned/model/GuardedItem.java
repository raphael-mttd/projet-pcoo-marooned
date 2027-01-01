package fr.uca.marooned.model;

import java.util.List;

/** Objet caché tant que ses gardiens sont en vie : on ne peut ni le voir, ni le ramasser. */
public class GuardedItem extends WorldItem implements Guarded {
    private final List<String> guardIds; // identifiants Tiled des monstres qui le gardent
    private final boolean dropped; // vrai si son gardien le laisse tomber là où il meurt
    private boolean revealed;

    public GuardedItem(String id, String itemId, List<String> guardIds, boolean dropped,
                       float x, float y, float width, float height) {
        super(id, itemId, 1, false, x, y, width, height);
        this.guardIds = List.copyOf(guardIds);
        this.dropped = dropped;
    }

    @Override
    public void reveal() {
        revealed = true;
    }

    @Override
    public void interact(Player player) {
        if (revealed) {
            super.interact(player);
        }
    }

    @Override
    public boolean canInteract(Player player) {
        return revealed && super.canInteract(player);
    }

    @Override
    public List<String> getGuardIds() { return guardIds; }
    public boolean isDropped() { return dropped; }
    @Override
    public boolean isRevealed() { return revealed; }
}
