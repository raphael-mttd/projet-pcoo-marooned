package fr.uca.marooned.model;

/**
 * Patron Strategy pour le comportement de déplacement (IA, PNJ ou joueur).
 */
public interface MoveStrategy {
    void updatePosition(Entity entity, float delta);
}