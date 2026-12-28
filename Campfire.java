package fr.uca.marooned.model;

/** Feu de camp : le joueur s'y repose pour retrouver toute sa vie. */
public class Campfire extends Entity implements Interactable {

    public Campfire(String id, float x, float y, float width, float height) {
        super(id, "Campfire", x, y, width, height);
    }

    @Override
    public void update(float delta) {
        // Le feu ne bouge pas
    }

    @Override
    public void interact(Player player) {
        if (canInteract(player)) {
            player.heal(player.getMaxHp());
        }
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null && player.isAlive();
    }

    @Override
    public String getInteractionPrompt() {
        return "Se reposer";
    }
}
