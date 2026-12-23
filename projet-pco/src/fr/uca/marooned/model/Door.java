package fr.uca.marooned.model;

import java.util.Objects;

public class Door extends Entity implements Interactable {
    private final String doorId;
    private boolean locked;
    private boolean open;
    private final String requiredItemId;
    private final boolean consumeKey;

    public Door(String id, String doorId, float x, float y, float width, float height,
                boolean locked, String requiredItemId, boolean consumeKey) {
        super(id, "Door", x, y, width, height);
        this.doorId = Objects.requireNonNull(doorId, "doorId requis");
        this.locked = locked;
        this.open = !locked;
        this.requiredItemId = requiredItemId == null ? "" : requiredItemId;
        this.consumeKey = consumeKey;
    }

    @Override
    public void update(float delta) {}

    public boolean unlock(Player player) {
        if (!locked) {
            open = true;
            return true;
        }
        if (player == null || requiredItemId.isBlank() || !player.hasItem(requiredItemId)) {
            return false;
        }
        if (consumeKey) {
            player.removeItem(requiredItemId, 1);
        }
        locked = false;
        open = true;
        return true;
    }

    @Override
    public void interact(Player player) {
        if (!open) {
            unlock(player);
        }
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null && !open;
    }

    @Override
    public String getInteractionPrompt() {
        return open ? "Porte ouverte" : "Déverrouiller (" + requiredItemId + ")";
    }

    public String getDoorId() { return doorId; }
    public boolean isLocked() { return locked; }
    public boolean isOpen() { return open; }
    public String getRequiredItemId() { return requiredItemId; }
    public boolean isConsumeKey() { return consumeKey; }
}