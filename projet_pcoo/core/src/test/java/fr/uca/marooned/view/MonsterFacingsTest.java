package fr.uca.marooned.view;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.controller.SpawnPatrolStrategy;
import fr.uca.marooned.model.Monster;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MonsterFacingsTest {
    private static final float FRAME = 1 / 60f;
    private final MonsterFacings facings = new MonsterFacings();
    private final Monster monster = new Monster("1", "skeleton", 100, 100, 15, 24, 75, 50, 10, new SpawnPatrolStrategy(false));

    private Facing move(float x, float y, int frames, boolean hurt) {
        Facing facing = Facing.DOWN;
        for (int i = 0; i < frames; i++) {
            monster.setPosition(monster.getX() + x, monster.getY() + y);
            facing = facings.getFacing(monster, hurt, FRAME);
        }
        return facing;
    }

    @Test
    public void looksWhereItGoes() {
        assertEquals(Facing.DOWN, facings.getFacing(monster, false, FRAME)); // pas encore bougé
        assertEquals(Facing.of(new Vector2(1, 1)), move(1, 1, 5, false));
        assertEquals(Facing.of(new Vector2(-1, 0)), move(-1, 0, 30, false));
    }

    @Test
    public void keepsLookingTheSameWayWhenStillOrPushed() {
        Facing left = move(-1, 0, 30, false);
        assertEquals(left, move(0, 0, 10, false));
        assertEquals(left, move(5, 0, 10, true)); // repoussé par un coup
    }
}
