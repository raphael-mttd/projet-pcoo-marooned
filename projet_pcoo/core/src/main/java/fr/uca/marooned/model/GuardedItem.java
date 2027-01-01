package fr.uca.marooned.model;

import java.util.List;

/** Objet caché tant que ses gardiens sont en vie : on ne peut ni le voir, ni le ramasser. */
public class GuardedItem extends WorldItem {
    private final List<String> guardIds; // identifiants Tiled des monstres qui le gardent
    private boolean revealed;

    public GuardedItem(String id, String itemId, List<String> guardIds, float x, float y, float width, float height) {
        super(id, itemId, 1, false, x, y, width, height);
        this.guardIds = List.copyOf(guardIds);
    }

    /** Fait apparaître l'objet, pour de bon. */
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

    public List<String> getGuardIds() { return guardIds; }
    public boolean isRevealed() { return revealed; }
}
