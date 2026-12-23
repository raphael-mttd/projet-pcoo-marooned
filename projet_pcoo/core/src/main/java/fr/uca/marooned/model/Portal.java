package fr.uca.marooned.model;

import java.util.Objects;

public class Portal extends Entity implements Interactable {
    private final String targetMap;
    private final String targetSpawnId;
    private final boolean requiresInteraction;

    public Portal(String id, float x, float y, float width, float height,
                  String targetMap, String targetSpawnId, boolean requiresInteraction) {
        super(id, "Portal", x, y, width, height);
        this.targetMap = Objects.requireNonNull(targetMap, "targetMap requis");
        this.targetSpawnId = Objects.requireNonNull(targetSpawnId, "targetSpawnId requis");
        this.requiresInteraction = requiresInteraction;
    }

    @Override
    public void update(float delta) {}

    @Override
    public void interact(Player player) {
        // Transition de carte exécutée par le contrôleur / gestionnaire d'écrans
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null && player.isAlive();
    }

    @Override
    public String getInteractionPrompt() {
        return "Emprunter le passage";
    }

    public String getTargetMap() { return targetMap; }
    public String getTargetSpawnId() { return targetSpawnId; }
    public boolean isRequiresInteraction() { return requiresInteraction; }
}