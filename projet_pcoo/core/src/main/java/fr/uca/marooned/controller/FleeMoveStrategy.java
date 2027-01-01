package fr.uca.marooned.controller;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.physics.CollisionSystem;

/** Voleur : il se promène, s'enfuit quand sa cible approche, puis s'arrête, essoufflé. Un coup le fait repartir. */
public class FleeMoveStrategy implements MoveStrategy {
    private static final float RUN_DURATION = 1.6f; // durée d'une course, en secondes
    private static final float REST_DURATION = 1.5f; // durée de l'essoufflement
    private static final float RUN_SPEED = 200; // en pixels par seconde (Edward marche à 150)
    private static final float FEAR_SPEED = 60; // vitesse gagnée petit à petit, quand sa vie baisse
    private static final float PANIC_SPEED = 150; // vitesse en plus juste après un coup
    private static final float PANIC_DURATION = 0.5f;
    private static final float CHOICE_DELAY = 0.15f; // temps entre deux choix de direction
    private static final int DIRECTIONS = 16; // nombre de directions essayées
    private static final float SIGHT = 160; // distance à laquelle il voit les murs
    private static final float SIGHT_STEP = 16;
    private static final float TOO_CLOSE = 32; // il évite de passer aussi près de sa cible...
    private static final float GRAZE_PENALTY = 50; // ... sauf s'il est coincé : il préfère alors filer sous son nez
    private static final int EXITS = 8; // directions essayées pour compter les sorties d'un endroit
    private static final float EXIT_LENGTH = 64; // une sortie doit être libre sur cette distance
    private static final float EXIT_BONUS = 40; // points par sortie : un coin en a peu, il l'évite
    private static final float KEEP_BONUS = 20; // préfère garder sa direction, pour ne pas hésiter

    public enum Phase { CALM, RUN, TIRED }

    private Entity target; // celui qu'il fuit, ou null si on ne le connaît pas encore
    private float fearDistance; // distance à laquelle il prend peur
    private CollisionSystem collisions; // pour voir les murs
    private MoveStrategy walk = new SpawnPatrolStrategy(false); // sa promenade
    private Phase phase = Phase.CALM;
    private float time; // temps passé dans cette phase
    private float sinceChoice; // temps écoulé depuis le dernier choix de direction
    private final Vector2 heading = new Vector2(); // direction de la course, de longueur 1
    private boolean panicking; // cette course a commencé par un coup
    private int lastHp = -1; // sa vie à l'image d'avant, -1 au début

    /** Donne celui qu'il fuit, la distance à laquelle il prend peur, et les murs. */
    public void setTarget(Entity target, float fearDistance, CollisionSystem collisions) {
        this.target = target;
        this.fearDistance = fearDistance;
        this.collisions = collisions;
        calmDown();
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (target == null) {
            return;
        }
        time += delta;
        if (wasHit(entity)) {
            startRunning();
            panicking = true;
        }
        boolean afraid = centerOf(entity).dst(centerOf(target)) <= fearDistance;
        switch (phase) {
            case CALM -> {
                if (afraid) {
                    startRunning();
                } else {
                    walk.updatePosition(entity, delta);
                }
            }
            case RUN -> {
                if (time >= RUN_DURATION) {
                    start(Phase.TIRED);
                } else {
                    run(entity, delta);
                }
            }
            case TIRED -> {
                if (time >= REST_DURATION) {
                    if (afraid) {
                        startRunning();
                    } else {
                        calmDown();
                    }
                }
            }
        }
    }

    public Phase getPhase() {
        return phase;
    }

    /** Temps passé dans la phase en cours, pour animer les gouttes de sueur. */
    public float getTime() {
        return time;
    }

    /** Vrai s'il court plutôt de haut en bas. */
    public boolean isVertical() {
        return phase != Phase.CALM && Math.abs(heading.y) > Math.abs(heading.x);
    }

    /** Vrai s'il a perdu de la vie depuis l'image d'avant. */
    private boolean wasHit(Entity entity) {
        int hp = entity instanceof Monster monster ? monster.getHp() : 0;
        boolean hit = lastHp > hp;
        lastHp = hp;
        return hit;
    }

    private void run(Entity entity, float delta) {
        sinceChoice += delta;
        if (sinceChoice >= CHOICE_DELAY) {
            chooseHeading(entity);
            sinceChoice = 0;
        }
        float distance = speedOf(entity) * delta;
        entity.setPosition(entity.getX() + heading.x * distance, entity.getY() + heading.y * distance);
    }

    /** Plus il est blessé, plus il court vite. Juste après un coup, il détale. */
    private float speedOf(Entity entity) {
        float lost = entity instanceof Monster monster ? 1 - (float) monster.getHp() / monster.getMaxHp() : 0;
        float panic = panicking && time < PANIC_DURATION ? PANIC_SPEED : 0;
        return RUN_SPEED + FEAR_SPEED * lost + panic;
    }

    /** Essaie des directions tout autour de lui, et garde la meilleure. */
    private void chooseHeading(Entity entity) {
        Vector2 best = new Vector2();
        float bestScore = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < DIRECTIONS; i++) {
            Vector2 direction = new Vector2(1, 0).rotateDeg(i * 360f / DIRECTIONS);
            float score = scoreOf(entity, direction) + KEEP_BONUS * direction.dot(heading);
            if (score > bestScore) {
                bestScore = score;
                best = direction;
            }
        }
        heading.set(best);
    }

    /** Note d'une direction : loin de la cible au bout du chemin libre, avec beaucoup de sorties pour repartir,
     * et sans frôler la cible en route. */
    private float scoreOf(Entity entity, Vector2 direction) {
        Vector2 threat = centerOf(target);
        Vector2 end = centerOf(entity);
        float start = end.dst(threat);
        float closest = start;
        float reached = 0; // longueur du chemin libre
        for (float ahead = SIGHT_STEP; ahead <= SIGHT && isFree(entity, new Vector2(direction).scl(ahead)); ahead += SIGHT_STEP) {
            reached = ahead;
            end = centerOf(entity).mulAdd(direction, ahead);
            closest = Math.min(closest, end.dst(threat));
        }
        boolean grazes = closest < TOO_CLOSE && closest < start;
        return end.dst(threat) + EXIT_BONUS * countExits(entity, direction, reached) - (grazes ? GRAZE_PENALTY : 0);
    }

    /** Nombre de directions par où il pourrait repartir, une fois arrivé au bout de ce chemin. */
    private int countExits(Entity entity, Vector2 direction, float reached) {
        int exits = 0;
        for (int i = 0; i < EXITS; i++) {
            Vector2 exit = new Vector2(EXIT_LENGTH, 0).rotateDeg(i * 360f / EXITS);
            if (isFree(entity, exit.mulAdd(direction, reached))) {
                exits++;
            }
        }
        return exits;
    }

    /** Vrai s'il ne toucherait aucun mur après ce déplacement. */
    private boolean isFree(Entity entity, Vector2 move) {
        Rectangle box = CollisionSystem.boxOf(entity);
        box.setPosition(box.x + move.x, box.y + move.y);
        Rectangle resolved = new Rectangle(box);
        collisions.resolve(resolved);
        return MathUtils.isEqual(box.x, resolved.x, 0.01f) && MathUtils.isEqual(box.y, resolved.y, 0.01f);
    }

    private void startRunning() {
        start(Phase.RUN);
        panicking = false;
        sinceChoice = CHOICE_DELAY; // choisit une direction tout de suite
    }

    /** Reprend sa promenade, autour de l'endroit où il est maintenant. */
    private void calmDown() {
        walk = new SpawnPatrolStrategy(false);
        heading.setZero();
        start(Phase.CALM);
    }

    private void start(Phase next) {
        phase = next;
        time = 0;
    }

    private Vector2 centerOf(Entity entity) {
        return new Vector2(entity.getX() + entity.getWidth() / 2, entity.getY() + entity.getHeight() / 2);
    }
}
