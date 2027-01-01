package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.physics.CollisionSystem;

/** Stratégie d'un monstre qui réagit à une cible : il la poursuit, l'attaque ou la fuit. */
public interface TargetedStrategy extends MoveStrategy {
    /**
     * Donne au monstre ce qu'il doit connaître de la carte. Rappelée à chaque entrée sur la carte.
     *
     * @param target la cible (Edward)
     * @param distance distance à laquelle le monstre réagit, réglée dans Tiled ({@code aggroRadius})
     * @param collisions les murs de la carte, pour les stratégies qui en ont besoin
     */
    void setTarget(Entity target, float distance, CollisionSystem collisions);
}
