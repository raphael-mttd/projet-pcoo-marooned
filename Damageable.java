package fr.uca.marooned.model;

/**
 * Contrat pour toute entité possédant des points de vie.
 */
public interface Damageable {
    void takeDamage(int amount);
    void heal(int amount);
    int getHp();
    int getMaxHp();
    boolean isAlive();
}