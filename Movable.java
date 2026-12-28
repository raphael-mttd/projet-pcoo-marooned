package fr.uca.marooned.model;

/**
 * Contrat pour toute entité capable de se déplacer.
 */
public interface Movable {
    void move(float dx, float dy);
    float getSpeed();
    void setSpeed(float speed);
    MoveStrategy getMoveStrategy();
    void setMoveStrategy(MoveStrategy strategy);
}