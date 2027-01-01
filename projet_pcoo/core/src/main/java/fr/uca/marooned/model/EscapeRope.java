package fr.uca.marooned.model;

import java.util.List;

/** Corde qui ramène Edward dehors avec la touche E. Elle tombe du plafond quand ses gardiens sont vaincus. */
public class EscapeRope extends Portal implements Guarded {
    private final List<String> guardIds;
    private boolean revealed;

    public EscapeRope(String id, String targetMap, String targetSpawnId, List<String> guardIds,
                      float x, float y, float width, float height) {
        super(id, x, y, width, height, targetMap, targetSpawnId, true); // true : il faut appuyer sur E
        this.guardIds = List.copyOf(guardIds);
    }

    @Override
    public boolean canInteract(Player player) {
        return revealed && super.canInteract(player);
    }

    @Override
    public String getInteractionPrompt() {
        return "Utiliser la corde";
    }

    @Override
    public void reveal() {
        revealed = true;
    }

    @Override
    public List<String> getGuardIds() { return guardIds; }
    @Override
    public boolean isRevealed() { return revealed; }
}
