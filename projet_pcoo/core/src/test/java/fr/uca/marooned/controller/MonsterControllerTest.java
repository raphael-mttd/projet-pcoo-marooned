package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class MonsterControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final Monster crab = new Monster("m1", "giant_crab", 200, 200, 24, 16, 30, 60, 15,
            new SpawnPatrolStrategy(false));
    private final MonsterController monsters = new MonsterController();

    @Before
    public void setUp() {
        crab.setPatrolRadius(50);
        enterMapWithWalls();
    }

    @Test
    public void crabPatrolsAroundItsSpawn() {
        float[] range = patrolRange();
        assertEquals(150, range[0], 0.01f);
        assertEquals(250, range[1], 0.01f);
    }

    @Test
    public void crabTurnsBackAtWalls() {
        // Murs à 20 pixels du crabe, de chaque côté (il fait 24 de large)
        enterMapWithWalls(new Rectangle(244, 180, 20, 60), new Rectangle(160, 180, 20, 60));
        float[] range = patrolRange();
        assertEquals(180, range[0], 0.01f);
        assertEquals(220, range[1], 0.01f);
    }

    @Test
    public void anyTargetedStrategyReceivesEdwardDistanceAndWalls() {
        RecordingStrategy strategy = new RecordingStrategy(); // une stratégie que le contrôleur ne connaît pas
        Monster monster = new Monster("m2", "ghost", 300, 300, 16, 16, 10, 0, 0, strategy);
        monster.setAggroRadius(120);
        CollisionSystem collisions = new CollisionSystem(List.of(), 1000, 1000);
        monsters.enterMap(List.of(monster), collisions, player);
        assertSame(player, strategy.target);
        assertEquals(120, strategy.distance, 0);
        assertSame(collisions, strategy.collisions);
    }

    /** Retient seulement ce qu'on lui donne. */
    private static class RecordingStrategy implements TargetedStrategy {
        private Entity target;
        private float distance;
        private CollisionSystem collisions;

        @Override
        public void setTarget(Entity target, float distance, CollisionSystem collisions) {
            this.target = target;
            this.distance = distance;
            this.collisions = collisions;
        }

        @Override
        public void updatePosition(Entity entity, float delta) {
            // ne bouge pas
        }
    }

    @Test
    public void contactHurtsOnlyOncePerSecond() {
        crab.setSpeed(0);
        player.setPosition(200, 200);
        run(30); // une demi-seconde
        assertEquals(85, player.getHp());
        run(60); // une seconde de plus
        assertEquals(70, player.getHp());
    }

    @Test
    public void playerFarAwayIsNotHurt() {
        run(120);
        assertEquals(100, player.getHp());
        assertTrue(monsters.isPlayerVisible());
    }

    @Test
    public void deadCrabNeitherMovesNorHurts() {
        crab.takeDamage(30);
        player.setPosition(200, 200);
        run(60);
        assertEquals(200, crab.getX(), 0);
        assertEquals(100, player.getHp());
    }

    @Test
    public void pushedCrabSlidesBackThenStops() {
        crab.setSpeed(0);
        monsters.push(crab, new Vector2(-1, 0));
        run(3); // la moitié du recul
        assertEquals(192, crab.getX(), 0.01f);
        run(30);
        assertEquals(184, crab.getX(), 0.01f); // 16 pixels en tout
        assertEquals(200, crab.getY(), 0.01f);
    }

    @Test
    public void lastStrikePushesTheCrabWithoutHurting() {
        crab.takeDamage(30);
        player.setPosition(190, 200); // sur le trajet du recul
        monsters.push(crab, new Vector2(-1, 0));
        run(60);
        assertEquals(184, crab.getX(), 0.01f); // il a reculé, puis ne bouge plus
        assertEquals(100, player.getHp());
    }

    @Test
    public void wallStopsPushedCrab() {
        enterMapWithWalls(new Rectangle(170, 180, 20, 60)); // à 10 pixels à gauche du crabe
        crab.setSpeed(0);
        monsters.push(crab, new Vector2(-1, 0));
        run(30);
        assertEquals(190, crab.getX(), 0.01f);
    }

    @Test
    public void patrolZoneFollowsPushedCrab() {
        run(10);
        monsters.push(crab, new Vector2(1, 1)); // en diagonale
        run(10);
        float[] range = patrolRange();
        float shift = (float) (16 / Math.sqrt(2));
        assertEquals(150 + shift, range[0], 0.05f); // toujours 100 pixels de large
        assertEquals(250 + shift, range[1], 0.05f);
    }

    @Test
    public void verticalCrabPatrolsUpAndDown() {
        crab.setMoveStrategy(new SpawnPatrolStrategy(true));
        float[] range = verticalRange();
        assertEquals(150, range[0], 0.01f);
        assertEquals(250, range[1], 0.01f);
        assertEquals(200, crab.getX(), 0); // jamais sur le côté
    }

    @Test
    public void verticalCrabTurnsBackAtWalls() {
        crab.setMoveStrategy(new SpawnPatrolStrategy(true));
        // Murs à 20 pixels du crabe, en haut et en bas (il fait 16 de haut)
        enterMapWithWalls(new Rectangle(180, 236, 60, 20), new Rectangle(180, 160, 60, 20));
        float[] range = verticalRange();
        assertEquals(180, range[0], 0.01f);
        assertEquals(220, range[1], 0.01f);
    }

    @Test
    public void verticalPatrolZoneFollowsPushedCrab() {
        crab.setMoveStrategy(new SpawnPatrolStrategy(true));
        run(10);
        monsters.push(crab, new Vector2(1, 1)); // en diagonale
        run(10);
        float[] range = verticalRange();
        float shift = (float) (16 / Math.sqrt(2));
        assertEquals(150 + shift, range[0], 0.05f);
        assertEquals(250 + shift, range[1], 0.05f);
    }

    @Test
    public void skeletonChasesEdwardWhenHeIsNear() {
        Monster skeleton = enterMapWithSkeleton();
        player.setPosition(260, 200); // à 60 pixels
        run(30); // une demi-seconde à 60 pixels par seconde
        assertEquals(230, skeleton.getX(), 0.01f);
        run(60);
        assertEquals(80, player.getHp()); // il l'a rattrapé
    }

    @Test
    public void skeletonIgnoresEdwardFarAway() {
        Monster skeleton = enterMapWithSkeleton();
        player.setPosition(320, 200); // à 120 pixels, il ne voit qu'à 100
        run(60);
        assertEquals(200, skeleton.getX(), 0);
    }

    @Test
    public void wallStopsTheSkeleton() {
        Monster skeleton = enterMapWithSkeleton(new Rectangle(235, 100, 10, 200));
        player.setPosition(260, 200);
        run(120);
        assertEquals(220, skeleton.getX(), 0.01f); // il fait 15 de large
        assertEquals(100, player.getHp());
    }

    @Test
    public void undergroundSkeletonHurtsOnlyOnceOut() {
        Monster skeleton = new Monster("s1", "skeleton", 200, 200, 15, 24, 60, 60, 20, new AmbushMoveStrategy());
        skeleton.setAggroRadius(80);
        monsters.enterMap(List.of(skeleton), new CollisionSystem(List.of(), 400, 400), player);
        player.setPosition(200, 200); // juste au-dessus de lui
        run(40);
        assertEquals(100, player.getHp());
        run(20); // il est sorti
        assertEquals(80, player.getHp());
    }

    @Test
    public void bossIsHarmlessWhileResting() {
        BossMoveStrategy strategy = new BossMoveStrategy();
        Monster boss = enterMapWithBoss(strategy);
        player.setPosition(300, 200);
        assertNull(monsters.getFightingBoss()); // il dort encore
        for (int i = 0; i < 300 && strategy.getPhase() != BossMoveStrategy.Phase.REST; i++) {
            run(1);
            player.setPosition(0, 380); // loin de la charge
            if (strategy.getPhase() == BossMoveStrategy.Phase.SLEEP || strategy.getPhase() == BossMoveStrategy.Phase.WALK) {
                player.setPosition(300, 200);
            }
        }
        assertSame(boss, monsters.getFightingBoss());
        int hp = player.getHp();
        player.setPosition(boss.getX(), boss.getY());
        run(80);
        assertEquals(hp, player.getHp());
    }

    @Test
    public void thiefFleesFromEdwardWithoutHurtingHim() {
        Monster thief = new Monster("m9", "giant_crab", 300, 300, 24, 16, 75, 0, 0, new FleeMoveStrategy());
        thief.setAggroRadius(110);
        monsters.enterMap(List.of(thief), new CollisionSystem(List.of(), 1000, 1000), player);
        player.setPosition(290, 300);
        monsters.update(player, FRAME);
        assertEquals(100, player.getHp());
        assertTrue(monsters.isPlayerVisible()); // Edward ne clignote pas
        run(60);
        assertTrue(thief.getX() > 400);
    }

    @Test
    public void bossIsNotPushed() {
        Monster boss = enterMapWithBoss(new BossMoveStrategy());
        monsters.push(boss, new Vector2(1, 0));
        run(10);
        assertEquals(200, boss.getX(), 0);
    }

    private Monster enterMapWithBoss(BossMoveStrategy strategy) {
        Monster boss = new Monster("b1", "skeleton_captain", 200, 200, 30, 40, 200, 60, 25, strategy);
        boss.setAggroRadius(150);
        monsters.enterMap(List.of(boss), new CollisionSystem(List.of(), 400, 400), player);
        return boss;
    }

    private Monster enterMapWithSkeleton(Rectangle... walls) {
        Monster skeleton = new Monster("s1", "skeleton", 200, 200, 15, 24, 50, 60, 20, new ChaseMoveStrategy(0));
        skeleton.setAggroRadius(100);
        monsters.enterMap(List.of(skeleton), new CollisionSystem(List.of(walls), 400, 400), player);
        return skeleton;
    }

    private void enterMapWithWalls(Rectangle... walls) {
        monsters.enterMap(List.of(crab), new CollisionSystem(List.of(walls), 400, 400), player);
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            monsters.update(player, FRAME);
        }
    }

    /** Comme patrolRange(), mais de bas en haut. */
    private float[] verticalRange() {
        float min = crab.getY();
        float max = crab.getY();
        for (int i = 0; i < 1200; i++) {
            run(1);
            min = Math.min(min, crab.getY());
            max = Math.max(max, crab.getY());
        }
        return new float[] {min, max};
    }

    /** Positions extrêmes du crabe pendant 20 secondes. */
    private float[] patrolRange() {
        float min = crab.getX();
        float max = crab.getX();
        for (int i = 0; i < 1200; i++) {
            run(1);
            min = Math.min(min, crab.getX());
            max = Math.max(max, crab.getX());
        }
        return new float[] {min, max};
    }
}
