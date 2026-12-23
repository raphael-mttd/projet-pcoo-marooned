package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.List;

/** Fait bouger les monstres et blesse Edward quand il en touche un. */
public class MonsterController {
    private static final float INVINCIBILITY = 1; // durée sans dégâts après un coup, en secondes
    private static final float BLINK = 0.1f; // durée d'un clignotement

    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private CollisionSystem collisions;
    private float invincible; // temps d'invincibilité restant

    /** À appeler à chaque changement de carte. */
    public void enterMap(List<Entity> entities, CollisionSystem collisions) {
        this.entities = entities;
        this.collisions = collisions;
    }

    /** Appelée à chaque image : déplace les monstres vivants, puis vérifie s'ils touchent Edward. */
    public void update(Player player, float delta) {
        invincible = Math.max(0, invincible - delta);
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.isAlive()) {
                move(monster, Math.min(delta, 1 / 30f));
                hurtOnContact(monster, player);
            }
        }
    }

    /** Faux une fois sur deux pendant l'invincibilité, pour faire clignoter Edward. */
    public boolean isPlayerVisible() {
        return (int) (invincible / BLINK) % 2 == 0;
    }

    /** Le monstre suit sa stratégie, puis il est repoussé hors des murs. */
    private void move(Monster monster, float delta) {
        monster.update(delta);
        Rectangle box = CollisionSystem.boxOf(monster);
        collisions.resolve(box);
        monster.setPosition(box.x, box.y);
    }

    private void hurtOnContact(Monster monster, Player player) {
        if (invincible == 0 && CollisionSystem.boxOf(monster).overlaps(CollisionSystem.boxOf(player))) {
            player.takeDamage(monster.getDamage());
            invincible = INVINCIBILITY;
        }
    }
}
