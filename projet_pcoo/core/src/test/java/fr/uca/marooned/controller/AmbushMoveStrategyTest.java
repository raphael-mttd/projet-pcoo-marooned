package fr.uca.marooned.controller;

import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AmbushMoveStrategyTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final Player player = new Player("edward", 300, 200, 15, 24, 100, 150); // à 100 pixels
    private final AmbushMoveStrategy ambush = new AmbushMoveStrategy();
    private final Monster skeleton = new Monster("s1", "skeleton", 200, 200, 15, 24, 60, 60, 20, ambush);

    @Before
    public void setUp() {
        ambush.setTarget(player, 80, null);
    }

    @Test
    public void staysHiddenWhileEdwardIsFar() {
        run(120);
        assertTrue(AmbushMoveStrategy.isUnderground(skeleton));
        assertEquals(0, ambush.getProgress(), 0);
    }

    @Test
    public void risesWithoutMovingWhenEdwardComesNear() {
        player.setPosition(270, 200);
        run(25); // 0,4 seconde : la moitié
        assertEquals(0.5f, ambush.getProgress(), 0.02f);
        assertTrue(AmbushMoveStrategy.isUnderground(skeleton));
        assertEquals(200, skeleton.getX(), 0);
    }

    @Test
    public void keepsRisingEvenIfEdwardRunsAway() {
        player.setPosition(270, 200);
        run(1);
        player.setPosition(390, 200);
        run(60);
        assertFalse(AmbushMoveStrategy.isUnderground(skeleton));
    }

    @Test
    public void staysAtItsPlaceWhenEdwardIsAlreadyGone() {
        player.setPosition(270, 200);
        run(1);
        player.setPosition(900, 200); // très loin avant la fin de la sortie du sol
        run(120);
        assertFalse(AmbushMoveStrategy.isUnderground(skeleton));
        assertEquals(200, skeleton.getX(), 0);
        assertEquals(200, skeleton.getY(), 0);
    }

    @Test
    public void chasesFartherOnceOut() {
        player.setPosition(270, 200);
        run(51);
        player.setPosition(350, 200); // à 150 pixels : trop loin pour le faire sortir, pas pour être poursuivi
        float x = skeleton.getX();
        run(60);
        assertEquals(x + 60, skeleton.getX(), 0.1f);
    }

    @Test
    public void staysOutWhenEdwardComesBackToTheMap() {
        player.setPosition(270, 200);
        run(60);
        ambush.setTarget(player, 80, null); // rappelée à chaque entrée sur la carte
        assertFalse(AmbushMoveStrategy.isUnderground(skeleton));
    }

    @Test
    public void goesBackTheWayItCameWhenEdwardIsLost() {
        player.setPosition(270, 200);
        run(51); // il sort
        player.setPosition(300, 200);
        run(80);
        player.setPosition(skeleton.getX(), 320); // un virage : d'abord à droite, puis vers le haut
        run(60);
        float cornerX = skeleton.getX();
        assertTrue(skeleton.getY() > 240);

        player.setPosition(2000, 2000);
        run(30);
        assertEquals(cornerX, skeleton.getX(), 16); // il redescend d'abord, sans couper le virage
        assertTrue(skeleton.getY() < 240);
        run(200);
        assertEquals(200, skeleton.getX(), 0.1f);
        assertEquals(200, skeleton.getY(), 0.1f);
    }

    @Test
    public void otherMonstersAreNeverUnderground() {
        assertFalse(AmbushMoveStrategy.isUnderground(
                new Monster("m1", "giant_crab", 0, 0, 24, 16, 30, 50, 15, new SpawnPatrolStrategy(false))));
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            skeleton.update(FRAME);
        }
    }
}
