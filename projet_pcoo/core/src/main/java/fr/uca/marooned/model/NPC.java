package fr.uca.marooned.model;

import java.util.Objects;

public class NPC extends Entity implements Interactable {
    public static final String COCONUT_ITEM_ID = "coconut";
    public static final int BARNABY_REQUIRED_COCONUTS = 3;
    public static final String BARNABY_KEY_ITEM_ID = "bone_key";
    public static final String BARNABY_CUTLASS_ITEM_ID = "cutlass";

    private final String npcId;
    private final String displayName;
    private final String dialogueId;
    private final MoveStrategy moveStrategy;
    private boolean questCompleted;

    public NPC(String id, String npcId, String displayName, String dialogueId,
               float x, float y, float width, float height, MoveStrategy moveStrategy) {
        super(id, "NPC", x, y, width, height);
        this.npcId = Objects.requireNonNull(npcId, "npcId requis");
        this.displayName = Objects.requireNonNull(displayName, "displayName requis");
        this.dialogueId = Objects.requireNonNull(dialogueId, "dialogueId requis");
        this.moveStrategy = moveStrategy;
        this.questCompleted = false;
    }

    @Override
    public void update(float delta) {
        if (moveStrategy != null) {
            moveStrategy.updatePosition(this, delta);
        }
    }

    @Override
    public void interact(Player player) {
        if (!canInteract(player)) {
            return;
        }
        tryCompleteBarnabyQuest(player);
        // Déclenchement du dialogue géré côté UI / contrôleur via dialogueId
    }

    /**
     * Tente de valider la quête de Barnaby : échange 3 noix de coco contre la clé et le coutelas.
     * @return true si la quête vient d'être validée, false sinon.
     */
    public boolean tryCompleteBarnabyQuest(Player player) {
        if (!canInteract(player) || questCompleted || !isBarnaby()) {
            return false;
        }
        if (player.getItemQuantity(COCONUT_ITEM_ID) < BARNABY_REQUIRED_COCONUTS) {
            return false;
        }

        player.removeItem(COCONUT_ITEM_ID, BARNABY_REQUIRED_COCONUTS);
        player.addItem(BARNABY_KEY_ITEM_ID, 1);
        player.addItem(BARNABY_CUTLASS_ITEM_ID, 1);
        questCompleted = true;
        return true;
    }

    public boolean isBarnaby() {
        return "barnaby".equalsIgnoreCase(npcId) || "Barnaby".equalsIgnoreCase(displayName);
    }

    public boolean isQuestCompleted() {
        return questCompleted;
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