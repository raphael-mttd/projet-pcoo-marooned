package fr.uca.marooned.view;

import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Calcule les ombres des murs : les zones qu'ils cachent à celui qui regarde.
 * Des murs collés forment un seul bloc : seul le contour du bloc fait de l'ombre, et le bloc reste visible. */
public class ShadowCaster {
	private static final float STRETCH = 50; // l'ombre s'étire bien au-delà de l'écran
	private static final float OUTSIDE = 0.5f; // pour regarder juste à côté d'un mur, en pixels

	/** Un morceau du contour : ses deux bouts, et la direction qui sort du mur. */
	private record Edge(Vector2 start, Vector2 end, Vector2 outward) {
	}

	private final List<Edge> outline = new ArrayList<>();

	public ShadowCaster(List<Rectangle> walls) {
		for (Rectangle wall : walls) {
			float right = wall.x + wall.width;
			float top = wall.y + wall.height;
			for (float[] part : freeParts(walls, wall.x - OUTSIDE, wall.y, top, true)) {
				outline.add(new Edge(new Vector2(wall.x, part[0]), new Vector2(wall.x, part[1]), new Vector2(-1, 0)));
			}
			for (float[] part : freeParts(walls, right + OUTSIDE, wall.y, top, true)) {
				outline.add(new Edge(new Vector2(right, part[0]), new Vector2(right, part[1]), new Vector2(1, 0)));
			}
			for (float[] part : freeParts(walls, wall.y - OUTSIDE, wall.x, right, false)) {
				outline.add(new Edge(new Vector2(part[0], wall.y), new Vector2(part[1], wall.y), new Vector2(0, -1)));
			}
			for (float[] part : freeParts(walls, top + OUTSIDE, wall.x, right, false)) {
				outline.add(new Edge(new Vector2(part[0], top), new Vector2(part[1], top), new Vector2(0, 1)));
			}
		}
	}

	/** Un quadrilatère (x, y, x, y...) derrière chaque morceau du contour qui tourne le dos à l'œil. */
	public List<float[]> shadowsFrom(Vector2 eye) {
		List<float[]> shadows = new ArrayList<>();
		for (Edge edge : outline) {
			if (new Vector2(eye).sub(edge.start()).dot(edge.outward()) < 0) {
				shadows.add(stretch(edge.start(), edge.end(), eye));
			}
		}
		return shadows;
	}

	/** Les parties d'un côté, de from à to, qui ne sont pas collées à un autre mur.
	 * line est la position d'une ligne juste à côté : un x si le côté est vertical, sinon un y. */
	private static List<float[]> freeParts(List<Rectangle> walls, float line, float from, float to, boolean vertical) {
		List<float[]> parts = new ArrayList<>();
		parts.add(new float[] {from, to});
		for (Rectangle other : walls) {
			float near = vertical ? other.x : other.y;
			float thickness = vertical ? other.width : other.height;
			if (line > near && line < near + thickness) {
				float start = vertical ? other.y : other.x;
				parts = cut(parts, start, start + (vertical ? other.height : other.width));
			}
		}
		return parts;
	}

	/** Enlève de ces parties tout ce qui est entre start et end. */
	private static List<float[]> cut(List<float[]> parts, float start, float end) {
		List<float[]> left = new ArrayList<>();
		for (float[] part : parts) {
			if (part[0] < Math.min(part[1], start)) {
				left.add(new float[] {part[0], Math.min(part[1], start)});
			}
			if (part[1] > Math.max(part[0], end)) {
				left.add(new float[] {Math.max(part[0], end), part[1]});
			}
		}
		return left;
	}

	/** Étire un morceau du contour, en s'éloignant de l'œil. */
	private static float[] stretch(Vector2 start, Vector2 end, Vector2 eye) {
		return new float[] {
			start.x, start.y,
			end.x, end.y,
			end.x + (end.x - eye.x) * STRETCH, end.y + (end.y - eye.y) * STRETCH,
			start.x + (start.x - eye.x) * STRETCH, start.y + (start.y - eye.y) * STRETCH
		};
	}
}
