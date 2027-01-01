package fr.uca.marooned.model;

import java.util.Objects;

/** Panneau : Edward peut lire son texte, autant de fois qu'il veut. */
public class Sign extends Entity implements Interactable {
    private final String text;

    public Sign(String id, String text, float x, float y, float width, float height) {
        super(id, "Sign", x, y, width, height);
        this.text = Objects.requireNonNull(text, "text requis");
    }

    @Override
    public void update(float delta) {
        // Un panneau ne bouge pas
    }

    @Override
    public void interact(Player player) {
        // Lire ne change rien au jeu : le contrôleur affiche le texte
    }

    @Override
    public boolean canInteract(Player player) {
        return player != null;
    }

    @Override
    public String getInteractionPrompt() {
        return "Lire le panneau";
    }

    public String getText() { return text; }
}
