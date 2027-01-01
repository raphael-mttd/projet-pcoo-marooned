package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.controller.FleeMoveStrategy.Phase;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class FleeMoveStrategyTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final Player player = new Player("edward", 100, 100, 15, 24, 100, 150);
    private final FleeMoveStrategy flee = new FleeMoveStrategy();
    private final Monster crab = new Monster("54", "giant_crab", 600, 600, 24, 16, 75, 0, 0, flee);
    private CollisionSystem collisions;

    @Before
    public void setUp() {
        enterMapWithWalls();
    }

    @Test
    public void staysCalmWhenEdwardIsFar() {
        run(120);
        assertEquals(Phase.CALM, flee.getPhase());
        assertEquals(600, crab.getX(), 0);
    }

    @Test
    public void runsFasterThanEdwardThenGetsTired() {
        player.setPosition(540, 600);
        float before = distance();
        run(60);
        assertEquals(Phase.RUN, flee.getPhase());
        assertTrue(distance() > before + 180); // Edward ferait 150 pixels en une seconde
        run(45);
        assertEquals(Phase.TIRED, flee.getPhase());
        float x = crab.getX();
        run(60);
        assertEquals(x, crab.getX(), 0); // essoufflé, il ne bouge plus
        run(40);
        assertEquals(Phase.CALM, flee.getPhase()); // Edward est loin : il se calme
    }

    @Test
    public void hitMakesATiredCrabRunAgainAndFaster() {
        player.setPosition(540, 600);
        run(100);
        assertEquals(Phase.TIRED, flee.getPhase());
        player.setPosition(crab.getX() - 30, crab.getY());
        crab.takeDamage(50);
        float before = distance();
        run(60);
        assertEquals(Phase.RUN, flee.getPhase());
        assertTrue(distance() > before + 225); // 240 pixels par seconde, au lieu de 200
    }

    @Test
    public void doesNotStayStuckAgainstAWall() {
        enterMapWithWalls(new Rectangle(640, 0, 20, 2000)); // mur à droite, et Edward arrive par la gauche
        player.setPosition(540, 600);
        run(60);
        assertTrue(Math.abs(crab.getY() - 600) > 100); // il longe le mur
    }

    @Test
    public void avoidsCorners() {
        // Un coin en haut à droite. Edward arrive d'en bas à gauche : le plus loin de lui serait dans le coin
        enterMapWithWalls(new Rectangle(760, 0, 20, 2000), new Rectangle(0, 740, 2000, 20));
        player.setPosition(540, 540);
        run(95);
        float toRightWall = 760 - crab.getX() - 24;
        float toTopWall = 740 - crab.getY() - 16;
        assertTrue(Math.max(toRightWall, toTopWall) > 64); // il garde une sortie
    }

    private void enterMapWithWalls(Rectangle... walls) {
        collisions = new CollisionSystem(List.of(walls), 2000, 2000);
        flee.setTarget(player, 110, collisions);
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            crab.update(FRAME);
            Rectangle box = CollisionSystem.boxOf(crab); // comme MonsterController, on le garde hors des murs
            collisions.resolve(box);
            crab.setPosition(box.x, box.y);
        }
    }

    private float distance() {
        return (float) Math.hypot(crab.getX() - player.getX(), crab.getY() - player.getY());
    }
}
