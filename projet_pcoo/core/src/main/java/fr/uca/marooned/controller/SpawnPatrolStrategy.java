package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.model.PatrolMoveStrategy;

/** Patrouille autour du point de départ du monstre, et fait demi-tour devant un mur. */
public class SpawnPatrolStrategy implements MoveStrategy {
    private MoveStrategy patrol; // créée au premier déplacement, quand on connaît le monstre
    private float minX;
    private float maxX;
    private float expectedX; // où le monstre devrait être, si aucun mur ne l'a arrêté

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (patrol == null) {
            float radius = entity instanceof Monster monster ? monster.getPatrolRadius() : 0;
            setZone(entity.getX() - radius, entity.getX() + radius);
        } else if (entity.getX() < expectedX) {
            setZone(minX, entity.getX()); // un mur à droite : la zone s'arrête là
        } else if (entity.getX() > expectedX) {
            setZone(entity.getX(), maxX); // un mur à gauche
        }
        patrol.updatePosition(entity, delta);
        expectedX = entity.getX();
    }

    /** Déplace la zone avec le monstre quand il est poussé, sinon il croirait avoir touché un mur. */
    public void moveZone(float dx) {
        if (patrol != null) {
            setZone(minX + dx, maxX + dx);
            expectedX += dx;
        }
    }

    private void setZone(float minX, float maxX) {
        this.minX = minX;
        this.maxX = maxX;
        patrol = new PatrolMoveStrategy((minX + maxX) / 2, (maxX - minX) / 2);
    }
}
