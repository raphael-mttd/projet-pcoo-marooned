package fr.uca.marooned.model;

import java.util.Objects;

public class WorldItem extends Entity implements Interactable {
    private final String itemId;
    private final int quantity;
    private final boolean respawn;
    private boolean collected;

    public WorldItem(String id, String itemId, int quantity, boolean respawn,
                     float x, float y, float width, float height) {
        super(id, "Item", x, y, width, height);
        this.itemId = Objects.requireNonNull(itemId, "itemId requis");
        this.quantity = Math.max(1, quantity);
        this.respawn = respawn;
    }

    @Override
    public void update(float delta) {}

    @Override
    public void interact(Player player) {
        if (player != null && !collected) {
            player.addItem(itemId, quantity);
            collected = true;
        }
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null && !collected;
    }

    @Override
    public String getInteractionPrompt() {
        return "Ramasser " + itemId;
    }

    public String getItemId() { return itemId; }
    public int getQuantity() { return quantity; }
    public boolean isRespawn() { return respawn; }
    public boolean isCollected() { return collected; }
}