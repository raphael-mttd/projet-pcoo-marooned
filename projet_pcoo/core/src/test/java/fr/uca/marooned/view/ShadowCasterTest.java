package fr.uca.marooned.view;

import com.badlogic.gdx.math.Intersector;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ShadowCasterTest {
	private final Rectangle wall = new Rectangle(100, 0, 20, 100);
	private final Vector2 eye = new Vector2(50, 50); // à gauche du mur

	private boolean isHidden(float x, float y) {
		return isHiddenBy(List.of(wall), x, y);
	}

	private boolean isHiddenBy(List<Rectangle> walls, float x, float y) {
		return new ShadowCaster(walls).shadowsFrom(eye).stream()
			.anyMatch(shadow -> Intersector.isPointInPolygon(shadow, 0, shadow.length, x, y));
	}

	@Test
	public void hidesWhatIsBehindTheWall() {
		assertTrue(isHidden(150, 50));
		assertTrue(isHidden(600, 90));
	}

	@Test
	public void showsTheWallAndWhatIsInFront() {
		assertFalse(isHidden(110, 50)); // le mur
		assertFalse(isHidden(80, 50)); // devant
		assertFalse(isHidden(20, 50)); // dans le dos d'Edward
	}

	@Test
	public void showsWhatIsBesideTheWall() {
		assertFalse(isHidden(110, 200));
	}

	@Test
	public void touchingWallsDoNotShadeEachOther() {
		Rectangle next = new Rectangle(120, 0, 200, 40); // collé à droite du premier
		assertTrue(isHiddenBy(List.of(wall), 200, 20));
		assertFalse(isHiddenBy(List.of(wall, next), 200, 20)); // un seul bloc, visible en entier
		assertTrue(isHiddenBy(List.of(wall, next), 200, 60)); // le sol derrière reste caché
	}

	@Test
	public void separatedWallIsStillHidden() {
		assertTrue(isHiddenBy(List.of(wall, new Rectangle(160, 20, 40, 40)), 180, 40));
	}

	@Test
	public void movingAroundTheWallRevealsWhatItHid() {
		eye.set(150, 200);
		assertFalse(isHidden(150, 50));
	}
}
