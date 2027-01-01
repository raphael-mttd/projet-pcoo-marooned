package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.controller.BossMoveStrategy.Phase;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;

import java.util.List;

/** Fait bouger les monstres, les fait reculer quand ils sont touchés, et blesse Edward à leur contact. */
public class MonsterController {
    private static final float INVINCIBILITY = 1; // durée sans dégâts après un coup, en secondes
    private static final float BLINK = 0.1f; // durée d'un clignotement
    private static final float PUSH_DISTANCE = 16; // recul d'un monstre touché, en pixels
    private static final float PUSH_DURATION = 0.1f; // durée de ce recul

    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private CollisionSystem collisions;
    private float invincible; // temps d'invincibilité restant
    private Monster pushed; // le monstre qui recule, ou null
    private final Vector2 pushDirection = new Vector2(); // de longueur 1
    private float pushTime; // temps de recul restant

    /** À appeler à chaque changement de carte. Les monstres qui poursuivent prennent Edward pour cible. */
    public void enterMap(List<Entity> entities, CollisionSystem collisions, Player player) {
        this.entities = entities;
        this.collisions = collisions;
        this.pushed = null;
        for (Entity entity : entities) {
            if (entity instanceof Monster monster) {
                // La fabrique ne connaît ni Edward ni la distance de repérage réglée dans Tiled
                if (monster.getMoveStrategy() instanceof ChaseMoveStrategy) {
                    monster.setMoveStrategy(new ChaseMoveStrategy(player, monster.getAggroRadius()));
                } else if (monster.getMoveStrategy() instanceof AmbushMoveStrategy ambush) {
                    ambush.setTarget(player, monster.getAggroRadius());
                } else if (monster.getMoveStrategy() instanceof BossMoveStrategy boss) {
                    boss.setTarget(player, monster.getAggroRadius());
                } else if (monster.getMoveStrategy() instanceof FleeMoveStrategy flee) {
                    flee.setTarget(player, monster.getAggroRadius(), collisions);
                }
            }
        }
    }

    /** Fait reculer un monstre dans cette direction, pendant les prochaines images. Un boss ne recule pas. */
    public void push(Monster monster, Vector2 direction) {
        if (BossMoveStrategy.phaseOf(monster) != null) {
            return;
        }
        pushed = monster;
        pushDirection.set(direction).nor();
        pushTime = PUSH_DURATION;
    }

    /** Appelée à chaque image : déplace les monstres vivants, puis vérifie s'ils touchent Edward. */
    public void update(Player player, float delta) {
        invincible = Math.max(0, invincible - delta);
        for (Entity entity : entities) {
            if (entity instanceof Monster monster) {
                float step = Math.min(delta, 1 / 30f);
                if (monster == pushed) {
                    slide(monster, step); // même vaincu, il recule sous le dernier coup
                } else if (monster.isAlive()) {
                    move(monster, step);
                }
                if (monster.isAlive() && isDangerous(monster)) {
                    hurtOnContact(monster, player);
                }
            }
        }
    }

    /** Le boss en plein combat, ou null. */
    public Monster getFightingBoss() {
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.isAlive()) {
                Phase phase = BossMoveStrategy.phaseOf(monster);
                if (phase != null && phase != Phase.SLEEP) {
                    return monster;
                }
            }
        }
        return null;
    }

    /** Faux une fois sur deux pendant l'invincibilité, pour faire clignoter Edward. */
    public boolean isPlayerVisible() {
        return (int) (invincible / BLINK) % 2 == 0;
    }

    /** Le monstre suit sa stratégie, puis il est repoussé hors des murs. */
    private void move(Monster monster, float delta) {
        monster.update(delta);
        keepOutOfWalls(monster);
    }

    /** Le monstre touché glisse en arrière, et sa zone de patrouille avec lui. */
    private void slide(Monster monster, float delta) {
        float startX = monster.getX();
        float startY = monster.getY();
        float distance = PUSH_DISTANCE / PUSH_DURATION * Math.min(delta, pushTime);
        monster.move(pushDirection.x * distance, pushDirection.y * distance);
        keepOutOfWalls(monster);
        if (monster.getMoveStrategy() instanceof SpawnPatrolStrategy patrol) {
            patrol.moveZone(monster.getX() - startX, monster.getY() - startY);
        }
        pushTime -= delta;
        if (pushTime <= 0) {
            pushed = null; // il reprend sa stratégie
        }
    }

    private void keepOutOfWalls(Monster monster) {
        Rectangle box = CollisionSystem.boxOf(monster);
        collisions.resolve(box);
        monster.setPosition(box.x, box.y);
    }

    /** Un monstre sans dégâts, sous terre, ou un boss qui récupère ne blesse pas. */
    private boolean isDangerous(Monster monster) {
        return monster.getDamage() > 0 && !AmbushMoveStrategy.isUnderground(monster) && BossMoveStrategy.phaseOf(monster) != Phase.REST;
    }

    private void hurtOnContact(Monster monster, Player player) {
        if (invincible == 0 && CollisionSystem.boxOf(monster).overlaps(CollisionSystem.boxOf(player))) {
            player.takeDamage(monster.getDamage());
            invincible = INVINCIBILITY;
        }
    }
}
