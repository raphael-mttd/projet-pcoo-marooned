package fr.uca.marooned.view;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Calcule l'ombre d'un mur : la zone qu'il cache à celui qui regarde. Le mur lui-même reste visible. */
public final class ShadowCaster {
	private static final float STRETCH = 50; // l'ombre s'étire bien au-delà de l'écran

	private ShadowCaster() {
	}

	/** Un quadrilatère (x, y, x, y...) derrière chaque côté du mur que l'œil ne voit pas. */
	public static List<float[]> shadowsOf(Rectangle wall, Vector2 eye) {
		float left = wall.x;
		float right = wall.x + wall.width;
		float bottom = wall.y;
		float top = wall.y + wall.height;
		List<float[]> shadows = new ArrayList<>();
		if (eye.x > left) {
			shadows.add(stretch(left, bottom, left, top, eye));
		}
		if (eye.x < right) {
			shadows.add(stretch(right, bottom, right, top, eye));
		}
		if (eye.y > bottom) {
			shadows.add(stretch(left, bottom, right, bottom, eye));
		}
		if (eye.y < top) {
			shadows.add(stretch(left, top, right, top, eye));
		}
		return shadows;
	}

	/** Étire un côté du mur, en s'éloignant de l'œil. */
	private static float[] stretch(float x1, float y1, float x2, float y2, Vector2 eye) {
		return new float[] {
			x1, y1,
			x2, y2,
			x2 + (x2 - eye.x) * STRETCH, y2 + (y2 - eye.y) * STRETCH,
			x1 + (x1 - eye.x) * STRETCH, y1 + (y1 - eye.y) * STRETCH
		};
	}
}
