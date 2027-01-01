package fr.uca.marooned.view;

import com.badlogic.gdx.math.Vector2;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class FacingTest {
    private void check(float x, float y, int row, boolean flipped) {
        assertEquals(new Facing(row, flipped), Facing.of(new Vector2(x, y)));
    }

    @Test
    public void straightDirections() {
        check(0, -1, 0, false); // bas
        check(1, 0, 2, false); // droite
        check(-1, 0, 2, true); // gauche
        check(0, 1, 4, false); // haut
    }

    @Test
    public void diagonals() {
        check(1, -1, 1, false);
        check(-1, -1, 1, true);
        check(1, 1, 3, false);
        check(-1, 1, 3, true);
    }

    @Test
    public void picksTheClosestSide() {
        check(1, -0.1f, 2, false); // presque à droite, un peu en dessous
        check(1, 0.1f, 2, false);
    }
}
