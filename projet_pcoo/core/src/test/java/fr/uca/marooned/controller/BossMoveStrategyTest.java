package fr.uca.marooned.controller;

import fr.uca.marooned.controller.BossMoveStrategy.Phase;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class BossMoveStrategyTest {
    private static final float FRAME = 1 / 60f; // durée d'une image
    private static final float WALL = 800; // un mur à droite, loin du départ
    private static final float FLOOR = 200; // un mur en bas, que le boss touche déjà

    private final Player player = new Player("edward", 1000, 200, 30, 40, 100, 150);
    private final BossMoveStrategy strategy = new BossMoveStrategy();
    private final Monster boss = new Monster("b1", "skeleton_captain", 200, 200, 30, 40, 200, 60, 25, strategy);

    @Before
    public void setUp() {
        strategy.setTarget(player, 150, null);
    }

    @Test
    public void sleepsUntilEdwardComesNear() {
        run(60);
        assertEquals(Phase.SLEEP, strategy.getPhase());
        assertEquals(200, boss.getX(), 0);
        player.setPosition(340, 200);
        run(1);
        assertEquals(Phase.WALK, strategy.getPhase());
    }

    @Test
    public void phasesFollowEachOther() {
        player.setPosition(340, 200);
        runUntil(Phase.WALK);
        runUntil(Phase.AIM);
        runUntil(Phase.CHARGE);
        runUntil(Phase.REST);
        runUntil(Phase.WALK);
    }

    @Test
    public void standsStillWhileAimingAndResting() {
        player.setPosition(340, 200);
        runUntil(Phase.AIM);
        float x = boss.getX();
        run(30);
        assertEquals(x, boss.getX(), 0);
        runUntil(Phase.REST);
        x = boss.getX();
        run(60);
        assertEquals(x, boss.getX(), 0);
    }

    @Test
    public void chargesWhereEdwardWasAtTheSignal() {
        player.setPosition(340, 200);
        runUntil(Phase.AIM);
        float x = boss.getX();
        player.setPosition(x, 300); // il esquive vers le haut
        runUntil(Phase.REST);
        assertEquals(WALL, boss.getX(), 0.1f); // il ne s'arrête que contre le mur
        assertEquals(200, boss.getY(), 0.1f);
    }

    @Test
    public void slidingAlongAWallDoesNotStopTheCharge() {
        player.setPosition(340, 190); // un peu plus bas : il charge en frottant le mur du bas
        runUntil(Phase.REST);
        assertEquals(WALL, boss.getX(), 0.1f);
        assertEquals(FLOOR, boss.getY(), 0.1f);
    }

    @Test
    public void fallsAsleepWhenEdwardIsFarAway() {
        player.setPosition(340, 200);
        runUntil(Phase.WALK);
        player.setPosition(1000, 200);
        run(1);
        assertEquals(Phase.SLEEP, strategy.getPhase());
    }

    @Test
    public void otherMonstersHaveNoPhase() {
        assertNull(BossMoveStrategy.phaseOf(new Monster("s1", "skeleton", 0, 0, 15, 24, 60, 60, 20, null)));
    }

    /** Avance jusqu'au début de cette phase, en 5 secondes au plus. */
    private void runUntil(Phase phase) {
        for (int i = 0; i < 300 && strategy.getPhase() != phase; i++) {
            run(1);
        }
        assertEquals(phase, strategy.getPhase());
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            boss.update(FRAME);
            // Comme MonsterController, on le garde hors des murs
            boss.setPosition(Math.min(boss.getX(), WALL), Math.max(boss.getY(), FLOOR));
        }
    }
}
