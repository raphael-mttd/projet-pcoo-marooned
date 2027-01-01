package fr.uca.marooned.view;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Monster;

import java.util.HashMap;
import java.util.Map;

/** Retient de quel côté regarde chaque monstre, d'après son déplacement d'une image à l'autre. */
public class MonsterFacings {
    private static final float TURN_SPEED = 12; // plus c'est grand, plus il se retourne vite

    private final Map<Monster, Vector2> positions = new HashMap<>(); // où était chaque monstre à l'image d'avant
    private final Map<Monster, Vector2> directions = new HashMap<>(); // vers où il va, sans à-coups

    /** Côté vers lequel regarde ce monstre. Immobile ou repoussé par un coup, il garde le même. */
    public Facing getFacing(Monster monster, boolean hurt, float delta) {
        Vector2 position = new Vector2(monster.getX(), monster.getY());
        Vector2 before = positions.put(monster, position);
        if (before != null && !before.equals(position) && !hurt) {
            Vector2 move = new Vector2(position).sub(before).nor();
            Vector2 direction = directions.computeIfAbsent(monster, key -> new Vector2(move));
            direction.lerp(move, Math.min(TURN_SPEED * delta, 1));
        }
        return directions.containsKey(monster) ? Facing.of(directions.get(monster)) : Facing.DOWN;
    }

    /** Oublie les monstres de la carte précédente. */
    public void clear() {
        positions.clear();
        directions.clear();
    }
}
