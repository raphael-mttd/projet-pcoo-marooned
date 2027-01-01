package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Movable;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.ArrayList;
import java.util.List;

/** Embuscade : le monstre attend sous terre, sort du sol quand sa cible s'approche, puis la poursuit.
 * Quand il la perd de vue, il revient sur ses pas jusqu'à son point de départ. */
public class AmbushMoveStrategy implements TargetedStrategy {
    private static final float RISE = 0.8f; // durée de la sortie du sol, en secondes
    private static final float CHASE_FACTOR = 2.5f; // une fois sorti, il voit plus loin qu'à l'affût

    private static final float TRAIL_STEP = 16; // distance entre deux points retenus sur son chemin, en pixels

    private final List<Vector2> trail = new ArrayList<>(); // son chemin, depuis son point de départ
    private Entity target; // la cible, ou null si on ne la connaît pas encore
    private float triggerDistance; // distance à laquelle il sort
    private MoveStrategy chase; // la poursuite, une fois sorti
    private boolean triggered; // vrai dès qu'il a repéré sa cible
    private float time; // temps écoulé depuis le début de la sortie

    /** Donne la cible et la distance de sortie. Un monstre déjà sorti le reste. */
    @Override
    public void setTarget(Entity target, float triggerDistance, CollisionSystem collisions) {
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
            if (distanceToTarget(entity) <= triggerDistance * CHASE_FACTOR) {
                remember(new Vector2(entity.getX(), entity.getY()));
                chase.updatePosition(entity, delta);
            } else {
                goBack(entity, delta);
            }
        } else if (triggered) {
            time += delta;
        } else if (distanceToTarget(entity) <= triggerDistance) {
            triggered = true;
            remember(new Vector2(entity.getX(), entity.getY())); // dès maintenant : la cible peut déjà être loin quand il sort
        }
    }

    /** Retient cet endroit du chemin. S'il y est déjà passé, il oublie le détour qu'il vient de faire. */
    private void remember(Vector2 position) {
        for (int i = 0; i < trail.size(); i++) {
            if (trail.get(i).dst(position) < TRAIL_STEP) {
                trail.subList(i + 1, trail.size()).clear();
                return;
            }
        }
        trail.add(position);
    }

    /** Avance vers le dernier endroit retenu. Le premier est son point de départ : il s'y arrête. */
    private void goBack(Entity entity, float delta) {
        Vector2 position = new Vector2(entity.getX(), entity.getY());
        Vector2 goal = trail.get(trail.size() - 1);
        float step = ((Movable) entity).getSpeed() * delta;
        if (position.dst(goal) <= step) {
            position.set(goal);
            if (trail.size() > 1) {
                trail.remove(trail.size() - 1);
            }
        } else {
            position.add(new Vector2(goal).sub(position).setLength(step));
        }
        entity.setPosition(position.x, position.y);
    }

    private double distanceToTarget(Entity entity) {
        return Math.hypot(target.getX() - entity.getX(), target.getY() - entity.getY());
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
