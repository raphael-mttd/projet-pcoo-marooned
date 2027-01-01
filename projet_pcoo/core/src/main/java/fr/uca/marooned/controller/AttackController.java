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
    private static final float NUMBER = 0.8f; // durée d'affichage du nombre de dégâts

    private final Vector2 aim = new Vector2(0, -1); // direction du coup, de longueur 1
    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private Monster struckMonster; // le dernier monstre atteint, même sans dégâts, ou null
    private Monster hurtMonster; // le dernier monstre blessé, ou null
    private Monster newHit; // le monstre touché à cette image, ou null
    private final Vector2 hitSide = new Vector2(); // côté du monstre qui a été touché, de longueur 1
    private int lastDamage; // dégâts du dernier coup qui a atteint un monstre
    private float sinceAttack = COOLDOWN; // temps écoulé depuis le dernier coup

    /** À appeler à chaque changement de carte. */
    public void enterMap(List<Entity> entities) {
        this.entities = entities;
        this.struckMonster = null;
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

    /** Monstre au-dessus duquel afficher les dégâts, ou null. */
    public Monster getDamagedMonster() {
        return sinceAttack < NUMBER ? struckMonster : null;
    }

    /** Dégâts du dernier coup qui a atteint un monstre : 0 s'il ne craint pas les poings. */
    public int getLastDamage() {
        return lastDamage;
    }

    /** Côté où le monstre a été touché : (1, 0) si Edward l'a frappé depuis la droite. */
    public Vector2 getHitSide() {
        return hitSide;
    }

    /** Avancée de l'affichage des dégâts, de 0 (début) à 1 (fin). */
    public float getDamageProgress() {
        return Math.min(sinceAttack / NUMBER, 1);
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
        struckMonster = null;
        hurtMonster = null;
        Monster target = findNearest(player);
        if (target == null) {
            return;
        }
        if (resists(target, player)) {
            if (centerOf(player).dst(centerOf(target)) <= player.getAttackRange()) {
                struck(player, target, 0); // atteint, mais ni blessé ni repoussé
            }
            return;
        }
        int damage = player.attack(target);
        if (damage > 0) {
            struck(player, target, damage);
            hurtMonster = target;
            newHit = target;
        }
    }

    /** Vrai si l'arme d'Edward ne peut pas blesser ce monstre : c'est le monstre qui connaît la règle. */
    private boolean resists(Monster monster, Player player) {
        String weapon = player.hasItem(Player.CUTLASS_ITEM_ID) ? Player.CUTLASS_ITEM_ID : null; // null : les poings
        return !monster.canBeDamagedBy(weapon);
    }

    /** Retient le coup pour l'afficher, et le tourne vers le monstre atteint. */
    private void struck(Player player, Monster target, int damage) {
        struckMonster = target;
        lastDamage = damage;
        Vector2 toTarget = centerOf(target).sub(centerOf(player));
        if (!toTarget.isZero()) {
            aim.set(toTarget).nor();
        }
        hitSide.set(aim).scl(-1); // à l'opposé du coup, et fixe même si Edward se tourne ensuite
    }

    /** Le monstre vivant le plus proche d'Edward, ou null. */
    private Monster findNearest(Player player) {
        Monster nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.isAlive()
                    && !AmbushMoveStrategy.isUnderground(monster)) {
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
