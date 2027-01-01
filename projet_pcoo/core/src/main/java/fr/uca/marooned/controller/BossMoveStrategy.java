package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;

/** Mini-boss : il marche vers sa cible, se prépare, charge tout droit, puis récupère. */
public class BossMoveStrategy implements MoveStrategy {
    private static final float CHARGE_SPEED = 320; // en pixels par seconde
    private static final float SLEEP_FACTOR = 2.5f; // il se rendort si la cible est à 2,5 fois la distance de réveil

    /** Les phases du combat, avec leur durée en secondes. Endormi, il attend que la cible approche. */
    public enum Phase {
        SLEEP(0), WALK(1.5f), AIM(0.7f), CHARGE(0.6f), REST(1.5f);

        private final float duration;

        Phase(float duration) {
            this.duration = duration;
        }
    }

    private Entity target; // la cible, ou null si on ne la connaît pas encore
    private float wakeDistance; // distance à laquelle il se réveille
    private MoveStrategy walk; // la marche vers la cible
    private Phase phase = Phase.SLEEP;
    private float time; // temps passé dans cette phase
    private final Vector2 charge = new Vector2(); // direction de la charge, de longueur 1

    /** Donne la cible et la distance de réveil. Le combat reprend du début. */
    public void setTarget(Entity target, float wakeDistance) {
        this.target = target;
        this.wakeDistance = wakeDistance;
        this.walk = new ChaseMoveStrategy(target, Float.MAX_VALUE);
        start(Phase.SLEEP);
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (target == null) {
            return;
        }
        Vector2 toTarget = centerOf(target).sub(centerOf(entity));
        time += delta;
        switch (phase) {
            case SLEEP -> {
                if (toTarget.len() <= wakeDistance) {
                    start(Phase.WALK);
                }
            }
            case WALK -> {
                walk.updatePosition(entity, delta);
                if (toTarget.len() > wakeDistance * SLEEP_FACTOR) {
                    start(Phase.SLEEP);
                } else if (isPhaseOver()) {
                    charge.set(toTarget).nor(); // choisie au signal : bouger ensuite permet d'esquiver
                    start(Phase.AIM);
                }
            }
            case AIM -> {
                if (isPhaseOver()) {
                    start(Phase.CHARGE);
                }
            }
            case CHARGE -> {
                entity.setPosition(entity.getX() + charge.x * CHARGE_SPEED * delta,
                        entity.getY() + charge.y * CHARGE_SPEED * delta);
                if (isPhaseOver()) {
                    start(Phase.REST);
                }
            }
            case REST -> {
                if (isPhaseOver()) {
                    start(Phase.WALK);
                }
            }
        }
    }

    public Phase getPhase() {
        return phase;
    }

    /** Temps passé dans la phase en cours, pour faire clignoter le signal. */
    public float getTime() {
        return time;
    }

    /** La phase de ce monstre, ou null si ce n'est pas un boss. */
    public static Phase phaseOf(Monster monster) {
        return monster.getMoveStrategy() instanceof BossMoveStrategy boss ? boss.phase : null;
    }

    private boolean isPhaseOver() {
        return time >= phase.duration;
    }

    private void start(Phase next) {
        phase = next;
        time = 0;
    }

    private Vector2 centerOf(Entity entity) {
        return new Vector2(entity.getX() + entity.getWidth() / 2, entity.getY() + entity.getHeight() / 2);
    }
}
