package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;

import java.util.List;

/** Gère les coups d'Edward : choisit le monstre visé et limite la cadence. */
public class AttackController {
    private static final float COOLDOWN = 0.4f; // temps minimal entre deux coups, en secondes
    private static final float SWING = 0.15f; // durée d'affichage du coup
    private static final float HURT = 0.4f; // durée pendant laquelle le monstre touché est rouge et clignote
    private static final float BLINK = 0.1f; // durée d'un clignotement

    private final Vector2 aim = new Vector2(0, -1); // direction du coup, de longueur 1
    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private Monster hurtMonster; // le dernier monstre touché, ou null
    private Monster newHit; // le monstre touché à cette image, ou null
    private float sinceAttack = COOLDOWN; // temps écoulé depuis le dernier coup

    /** À appeler à chaque changement de carte. */
    public void enterMap(List<Entity> entities) {
        this.entities = entities;
        this.hurtMonster = null;
        this.newHit = null;
        this.sinceAttack = COOLDOWN;
    }

    /** Appelée à chaque image : donne un coup si on le demande et si le précédent est terminé. */
    public void update(Player player, Vector2 walk, boolean requested, float delta) {
        sinceAttack += delta;
        if (!isSwinging() && !walk.isZero()) {
            aim.set(walk).nor(); // sans cible, Edward frappe devant lui
        }
        if (requested && sinceAttack >= COOLDOWN) {
            strike(player);
        }
    }

    /** Monstre qui vient d'être touché, ou null. Donné une seule fois par coup, pour le faire reculer. */
    public Monster consumeHit() {
        Monster hit = newHit;
        newHit = null;
        return hit;
    }

    /** Vrai juste après un coup, le temps de le dessiner. */
    public boolean isSwinging() {
        return sinceAttack < SWING;
    }

    /** Direction du coup : vers le monstre touché, sinon devant Edward. */
    public Vector2 getAim() {
        return aim;
    }

    /** Vrai juste après que ce monstre a été touché. */
    public boolean isHurt(Monster monster) {
        return monster == hurtMonster && sinceAttack < HURT;
    }

    /** Faux une fois sur deux juste après un coup, pour faire clignoter le monstre touché. */
    public boolean isVisible(Monster monster) {
        return !isHurt(monster) || (int) (sinceAttack / BLINK) % 2 == 0;
    }

    /** Le modèle vérifie la portée et calcule les dégâts ; un coup dans le vide compte aussi. */
    private void strike(Player player) {
        sinceAttack = 0;
        hurtMonster = null;
        Monster target = findNearest(player);
        if (target != null && player.attack(target) > 0) {
            hurtMonster = target;
            newHit = target;
            Vector2 toTarget = centerOf(target).sub(centerOf(player));
            if (!toTarget.isZero()) {
                aim.set(toTarget).nor();
            }
        }
    }

    /** Le monstre vivant le plus proche d'Edward, ou null. */
    private Monster findNearest(Player player) {
        Monster nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.isAlive()) {
                float distance = centerOf(player).dst(centerOf(monster));
                if (distance < nearestDistance) {
                    nearest = monster;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }

    private Vector2 centerOf(Entity entity) {
        return new Vector2(entity.getX() + entity.getWidth() / 2, entity.getY() + entity.getHeight() / 2);
    }
}
