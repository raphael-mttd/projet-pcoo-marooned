package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.NPC;

import java.util.List;

/** Fait marcher un PNJ de point en point, sans intervention du joueur. */
public class Cutscene {
    private static final float SPEED = 130; // en pixels par seconde

    private final NPC actor;
    private final List<Vector2> path; // où il pose les pieds, dans l'ordre
    private final Vector2 direction = new Vector2();
    private int next; // indice du prochain point à atteindre

    public Cutscene(NPC actor, List<Vector2> path) {
        this.actor = actor;
        this.path = path;
    }

    /** Appelée à chaque image : avance vers le prochain point, sans le dépasser. */
    public void update(float delta) {
        if (isFinished()) {
            return;
        }
        Vector2 target = path.get(next);
        direction.set(target.x - (actor.getX() + actor.getWidth() / 2), target.y - actor.getY());
        float distance = direction.len();
        float step = SPEED * Math.min(delta, 1 / 30f);
        direction.nor();
        if (distance <= step) {
            actor.setPosition(target.x - actor.getWidth() / 2, target.y);
            next++;
        } else {
            actor.setPosition(actor.getX() + direction.x * step, actor.getY() + direction.y * step);
        }
    }

    public boolean isFinished() {
        return next >= path.size();
    }

    public NPC getActor() {
        return actor;
    }

    /** Direction de marche, pour choisir l'image du personnage. */
    public Vector2 getDirection() {
        return direction;
    }
}
