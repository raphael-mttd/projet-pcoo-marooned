package fr.uca.marooned.physics;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Player;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class CollisionSystemTest {
    private static final float DELTA = 0.001f; // écart toléré entre deux float

    // Un mur de 50 x 50 au milieu d'une carte de 200 x 200
    private final Rectangle wall = new Rectangle(100, 100, 50, 50);
    private final CollisionSystem collisions = new CollisionSystem(List.of(wall), 200, 200);

    @Test
    public void boxAwayFromWallsDoesNotMove() {
        assertResolved(20, 30, 20, 30);
    }

    @Test
    public void centerIsInTheMiddleOfTheEntity() {
        Vector2 center = CollisionSystem.centerOf(new Player("edward", 10, 20, 15, 24, 100, 150));
        assertEquals(17.5f, center.x, DELTA);
        assertEquals(32, center.y, DELTA);
    }

    @Test
    public void boxIsPushedOutByTheNearestSide() {
        assertResolved(85, 115, 80, 115); // entrée par la gauche
        assertResolved(145, 115, 150, 115); // par la droite
        assertResolved(115, 85, 115, 80); // par le bas
        assertResolved(115, 145, 115, 150); // par le haut
    }

    @Test
    public void boxSlidesAlongTwoTouchingWalls() {
        Rectangle above = new Rectangle(100, 150, 50, 50); // collé au-dessus du premier
        for (List<Rectangle> walls : List.of(List.of(wall, above), List.of(above, wall))) {
            Rectangle box = new Rectangle(148, 131, 20, 20); // monte en poussant vers la gauche
            new CollisionSystem(walls, 200, 200).resolve(box);
            assertEquals(150, box.x, DELTA);
            assertEquals(131, box.y, DELTA); // pas repoussée vers le bas
        }
    }

    @Test
    public void boxTouchingTheWallDoesNotMove() {
        assertResolved(80, 115, 80, 115);
    }

    @Test
    public void boxStaysInsideTheMap() {
        assertResolved(-10, -5, 0, 0);
        assertResolved(195, 190, 180, 180);
    }

    @Test
    public void removedWallNoLongerBlocks() {
        // Un autre rectangle avec les mêmes valeurs, comme pour une porte ouverte
        collisions.removeWall(new Rectangle(100, 100, 50, 50));
        assertResolved(115, 115, 115, 115);
    }

    /** Place une boîte de 20 x 20 en (x, y) et vérifie où elle se retrouve. */
    private void assertResolved(float x, float y, float expectedX, float expectedY) {
        Rectangle box = new Rectangle(x, y, 20, 20);
        collisions.resolve(box);
        assertEquals(expectedX, box.x, DELTA);
        assertEquals(expectedY, box.y, DELTA);
    }
}
