package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MonsterControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final Monster crab = new Monster("m1", "giant_crab", 200, 200, 24, 16, 30, 60, 15,
            new SpawnPatrolStrategy());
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

    private void enterMapWithWalls(Rectangle... walls) {
        monsters.enterMap(List.of(crab), new CollisionSystem(List.of(walls), 400, 400));
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            monsters.update(player, FRAME);
        }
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
