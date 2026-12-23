package fr.uca.marooned.model;

/** Le bateau qui permet de quitter l'île, utilisable seulement une fois prêt. */
public class Boat extends Entity implements Interactable {
    private boolean ready; // réparé : on peut monter dedans
    private boolean boarded; // Edward est monté

    public Boat(String id, float x, float y, float width, float height) {
        super(id, "Boat", x, y, width, height);
    }

    @Override
    public void update(float delta) {
        // Le bateau ne bouge pas
    }

    @Override
    public void interact(Player player) {
        if (canInteract(player)) {
            boarded = true;
        }
    }

    @Override
    public boolean canInteract(Player player) {
        return ready && !boarded && player != null && player.isAlive();
    }

    @Override
    public String getInteractionPrompt() {
        return "Entrer dans le bateau";
    }

    public void setReady(boolean ready) {
        this.ready = ready;
    }

    public boolean isBoarded() {
        return boarded;
    }
}
