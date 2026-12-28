package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.model.PatrolMoveStrategy;

/** Patrouille autour du point de départ du monstre, de gauche à droite ou de haut en bas, et fait demi-tour devant un mur. */
public class SpawnPatrolStrategy implements MoveStrategy {
    private final boolean vertical; // de haut en bas, au lieu de gauche à droite
    private MoveStrategy patrol; // créée au premier déplacement, quand on connaît le monstre
    private float minX;
    private float maxX;
    private float expectedX; // où le monstre devrait être, si aucun mur ne l'a arrêté

    public SpawnPatrolStrategy(boolean vertical) {
        this.vertical = vertical;
    }

    /** Vrai si le monstre va de haut en bas. */
    public boolean isVertical() {
        return vertical;
    }

    /** PatrolMoveStrategy ne connaît que l'horizontale : pour la verticale, on échange x et y le temps du calcul. */
    @Override
    public void updatePosition(Entity entity, float delta) {
        if (vertical) {
            swapAxes(entity);
            patrol(entity, delta);
            swapAxes(entity);
        } else {
            patrol(entity, delta);
        }
    }

    private void swapAxes(Entity entity) {
        entity.setPosition(entity.getY(), entity.getX());
    }

    private void patrol(Entity entity, float delta) {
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
    public void moveZone(float dx, float dy) {
        float shift = vertical ? dy : dx;
        if (patrol != null) {
            setZone(minX + shift, maxX + shift);
            expectedX += shift;
        }
    }

    private void setZone(float minX, float maxX) {
        this.minX = minX;
        this.maxX = maxX;
        patrol = new PatrolMoveStrategy((minX + maxX) / 2, (maxX - minX) / 2);
    }
}
