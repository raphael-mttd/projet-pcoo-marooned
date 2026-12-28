package fr.uca.marooned.model;

/**
 * Contrat pour toute entité avec laquelle le joueur peut interagir.
 */
public interface Interactable {
    void interact(Player player);
    boolean canInteract(Player player);
    String getInteractionPrompt();
}