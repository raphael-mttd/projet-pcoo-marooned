package fr.uca.marooned.controller;

import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;

/** Embuscade : le monstre attend sous terre, sort du sol quand sa cible s'approche, puis la poursuit. */
public class AmbushMoveStrategy implements MoveStrategy {
    private static final float RISE = 0.8f; // durée de la sortie du sol, en secondes
    private static final float CHASE_FACTOR = 2.5f; // une fois sorti, il voit plus loin qu'à l'affût

    private Entity target; // la cible, ou null si on ne la connaît pas encore
    private float triggerDistance; // distance à laquelle il sort
    private MoveStrategy chase; // la poursuite, une fois sorti
    private boolean triggered; // vrai dès qu'il a repéré sa cible
    private float time; // temps écoulé depuis le début de la sortie

    /** Donne la cible et la distance de sortie. Un monstre déjà sorti le reste. */
    public void setTarget(Entity target, float triggerDistance) {
        this.target = target;
        this.triggerDistance = triggerDistance;
        this.chase = new ChaseMoveStrategy(target, triggerDistance * CHASE_FACTOR);
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (target == null) {
            return;
        }
        if (isOut()) {
            chase.updatePosition(entity, delta);
        } else if (triggered) {
            time += delta;
        } else {
            triggered = Math.hypot(target.getX() - entity.getX(), target.getY() - entity.getY()) <= triggerDistance;
        }
    }

    /** Avancée de la sortie du sol, de 0 (caché) à 1 (sorti). */
    public float getProgress() {
        return Math.min(time / RISE, 1);
    }

    private boolean isOut() {
        return time >= RISE;
    }

    /** Vrai si ce monstre est encore sous terre, même en partie : il ne peut ni blesser, ni être touché. */
    public static boolean isUnderground(Monster monster) {
        return monster.getMoveStrategy() instanceof AmbushMoveStrategy ambush && !ambush.isOut();
    }
}
