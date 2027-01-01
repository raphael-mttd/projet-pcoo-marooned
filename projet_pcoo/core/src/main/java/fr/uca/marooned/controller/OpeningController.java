package fr.uca.marooned.controller;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Ouvre les portes et les grilles petit à petit. Les collisions d'une porte suivent son panneau pendant qu'il tourne. */
public class OpeningController {
    static final float DURATION = 0.6f; // temps pour s'ouvrir, en secondes
    // Le panneau tourne autour d'un gond, placé par rapport au rectangle Tiled de la porte
    private static final float HINGE_X = 16;
    private static final float HINGE_Y = 58;
    private static final float PANEL_LENGTH = 54;
    private static final float CLOSED_ANGLE = 90; // en degrés : fermé, il descend depuis le gond
    private static final float OPEN_ANGLE = 5; // ouvert, il part vers la droite
    // Les collisions sont des rectangles droits : le panneau est découpé en petits blocs alignés
    private static final int BLOCKS = 7;
    private static final float BLOCK_WIDTH = 16;
    private static final float BLOCK_HEIGHT = 40; // avec la hauteur des os
    private static final float BLOCK_FRONT = 8; // partie du bloc devant le pied des os

    private final Map<Entity, Float> openings = new HashMap<>(); // ce qui s'ouvre, et depuis combien de temps
    private final Map<Door, List<Rectangle>> panels = new HashMap<>(); // les blocs de chaque porte ouverte ou qui s'ouvre
    private CollisionSystem collisions;

    /** À appeler à chaque changement de carte. Une porte déjà ouverte le reste, sans animation. */
    public void enterMap(List<Entity> entities, CollisionSystem collisions) {
        this.collisions = collisions;
        openings.clear();
        panels.clear();
        for (Entity entity : entities) {
            if (entity instanceof Door door && door.isOpen()) {
                movePanel(door, 1);
            }
        }
    }

    /** Commence à ouvrir une porte ou une grille. */
    public void start(Entity passage) {
        openings.put(passage, 0f);
        if (passage instanceof Door door) {
            collisions.removeWall(CollisionSystem.boxOf(door)); // remplacé par le panneau, qui va tourner
            movePanel(door, 0);
        }
    }

    /** Appelée à chaque image. Le panneau d'une porte tourne ; une grille libère le passage quand elle est en haut. */
    public void update(float delta) {
        openings.replaceAll((passage, time) -> time + delta);
        openings.entrySet().removeIf(opening -> {
            boolean finished = opening.getValue() >= DURATION;
            if (opening.getKey() instanceof Door door) {
                movePanel(door, Math.min(opening.getValue() / DURATION, 1));
            } else if (finished) {
                collisions.removeWall(CollisionSystem.boxOf(opening.getKey()));
            }
            return finished;
        });
    }

    /** Avancement : 0 = fermé, 1 = grand ouvert. open : vrai si le modèle dit que ce passage est ouvert. */
    public float getProgress(Entity passage, boolean open) {
        if (!open) {
            return 0;
        }
        return openings.containsKey(passage) ? openings.get(passage) / DURATION : 1;
    }

    /** Met les collisions du panneau à la place qui correspond à cet avancement, de 0 (fermé) à 1 (ouvert). */
    private void movePanel(Door door, float progress) {
        panels.getOrDefault(door, List.of()).forEach(collisions::removeWall);
        List<Rectangle> blocks = blocksOf(door, MathUtils.lerp(CLOSED_ANGLE, OPEN_ANGLE, progress));
        blocks.forEach(collisions::addWall);
        panels.put(door, blocks);
    }

    /** Les blocs du panneau pour cet angle, du gond jusqu'au bout. */
    private List<Rectangle> blocksOf(Door door, float angle) {
        List<Rectangle> blocks = new ArrayList<>();
        for (int i = 0; i < BLOCKS; i++) {
            float distance = PANEL_LENGTH * i / (BLOCKS - 1);
            float x = door.getX() + HINGE_X + distance * MathUtils.cosDeg(angle);
            float y = door.getY() + HINGE_Y - distance * MathUtils.sinDeg(angle);
            blocks.add(new Rectangle(x - BLOCK_WIDTH / 2, y - BLOCK_FRONT, BLOCK_WIDTH, BLOCK_HEIGHT));
        }
        return blocks;
    }
}
