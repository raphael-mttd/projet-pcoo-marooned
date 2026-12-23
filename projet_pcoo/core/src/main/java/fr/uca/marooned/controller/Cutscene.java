package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Entity;

import java.util.List;

/** Déplace une entité de point en point, avec ses passagers, sans intervention du joueur. */
public class Cutscene {
    private final Entity actor; // un PNJ, un bateau...
    private final List<Vector2> path; // où passe le bas de l'entité, dans l'ordre
    private final float speed; // en pixels par seconde
    private final List<Entity> passengers; // ceux qui se déplacent avec elle
    private final Vector2 direction = new Vector2();
    private final float length; // longueur totale du trajet, en pixels
    private float travelled; // distance déjà parcourue
    private int next; // indice du prochain point à atteindre

    public Cutscene(Entity actor, List<Vector2> path, float speed, Entity... passengers) {
        this.actor = actor;
        this.path = path;
        this.speed = speed;
        this.passengers = List.of(passengers);
        this.length = computeLength();
    }

    /** Appelée à chaque image : avance vers le prochain point, sans le dépasser. */
    public void update(float delta) {
        if (isFinished()) {
            return;
        }
        Vector2 target = path.get(next);
        direction.set(target.x - (actor.getX() + actor.getWidth() / 2), target.y - actor.getY());
        float distance = direction.len();
        float step = Math.min(speed * Math.min(delta, 1 / 30f), distance);
        if (step == distance) {
            next++; // point atteint à cette image
        }
        travelled += step;
        direction.nor();
        moveBy(actor, step);
        for (Entity passenger : passengers) {
            moveBy(passenger, step);
        }
    }

    private void moveBy(Entity entity, float step) {
        entity.setPosition(entity.getX() + direction.x * step, entity.getY() + direction.y * step);
    }

    /** Additionne les distances entre les points, depuis la position de départ. */
    private float computeLength() {
        Vector2 previous = new Vector2(actor.getX() + actor.getWidth() / 2, actor.getY());
        float total = 0;
        for (Vector2 point : path) {
            total += previous.dst(point);
            previous = point;
        }
        return total;
    }

    /** Part du trajet déjà parcourue, de 0 (départ) à 1 (arrivée). */
    public float getProgress() {
        return length == 0 ? 1 : Math.min(travelled / length, 1);
    }

    public boolean isFinished() {
        return next >= path.size();
    }

    public Entity getActor() {
        return actor;
    }

    /** Direction de marche, pour choisir l'image du personnage. */
    public Vector2 getDirection() {
        return direction;
    }
}
