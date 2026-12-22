package fr.uca.marooned.model;

import java.util.Objects;

public class NPC extends Entity implements Interactable {
    private final String npcId;
    private final String displayName;
    private final String dialogueId;
    private final MoveStrategy moveStrategy;

    public NPC(String id, String npcId, String displayName, String dialogueId,
               float x, float y, float width, float height, MoveStrategy moveStrategy) {
        super(id, "NPC", x, y, width, height);
        this.npcId = Objects.requireNonNull(npcId, "npcId requis");
        this.displayName = Objects.requireNonNull(displayName, "displayName requis");
        this.dialogueId = Objects.requireNonNull(dialogueId, "dialogueId requis");
        this.moveStrategy = moveStrategy;
    }

    @Override
    public void update(float delta) {
        if (moveStrategy != null) {
            moveStrategy.updatePosition(this, delta);
        }
    }

    @Override
    public void interact(Player player) {
        // Déclenchement du dialogue géré côté UI / contrôleur via dialogueId
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null && player.isAlive();
    }

    @Override
    public String getInteractionPrompt() {
        return "Parler à " + displayName;
    }

    public String getNpcId() { return npcId; }
    public String getDisplayName() { return displayName; }
    public String getDialogueId() { return dialogueId; }
    public MoveStrategy getMoveStrategy() { return moveStrategy; }
}