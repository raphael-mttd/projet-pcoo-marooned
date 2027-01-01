package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

import java.util.List;

/** Dans une grotte sombre, ne montre que ce qu'Edward peut voir : ni derrière les murs, ni trop loin de sa lumière. */
public class SightRenderer implements Disposable {
	private static final float BARE_RADIUS = 95; // portée de sa vue sans torche, en pixels
	private static final float BARE_DARKNESS = 0.97f; // noirceur au-delà, de 0 à 1
	private static final float TORCH_RADIUS = 270;
	private static final float TORCH_DARKNESS = 0.85f;
	private static final float CLEAR_PART = 0.35f; // partie du rayon où l'on voit parfaitement
	private static final float CHANGE_SPEED = 4; // vitesse à laquelle la lumière change
	private static final float FLICKER = 4; // la flamme fait bouger le bord de la lumière
	private static final float FLICKER_SPEED = 9;
	private static final float FAR = 2000; // plus loin que les bords de l'écran
	private static final int SLICES = 48; // le cercle de lumière est découpé en parts

	private final ShapeRenderer shapes = new ShapeRenderer();
	private ShadowCaster shadows; // les ombres des murs de la carte affichée
	private float radius = BARE_RADIUS;
	private float darkness = BARE_DARKNESS;
	private float time;

	/** À appeler à chaque changement de carte. */
	public void setWalls(List<Rectangle> walls) {
		shadows = new ShadowCaster(walls);
	}

	/** Fait grandir ou baisser la lumière petit à petit. Une salle éclairée n'a pas de noir au loin. */
	public void update(boolean hasTorch, boolean inLitRoom, float delta) {
		time += delta;
		float change = Math.min(CHANGE_SPEED * delta, 1);
		float targetDarkness = hasTorch ? TORCH_DARKNESS : BARE_DARKNESS;
		radius = MathUtils.lerp(radius, hasTorch ? TORCH_RADIUS : BARE_RADIUS, change);
		darkness = MathUtils.lerp(darkness, inLitRoom ? 0 : targetDarkness, change);
	}

	/** Assombrit ce qui est loin, puis cache ce qui est derrière les murs. */
	public void render(Vector2 eye, Matrix4 projection) {
		Gdx.gl.glEnable(GL20.GL_BLEND);
		Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
		shapes.setProjectionMatrix(projection);
		shapes.begin(ShapeRenderer.ShapeType.Filled);
		drawDistance(eye);
		shapes.setColor(Color.BLACK);
		for (float[] q : shadows.shadowsFrom(eye)) {
			shapes.triangle(q[0], q[1], q[2], q[3], q[4], q[5]);
			shapes.triangle(q[0], q[1], q[4], q[5], q[6], q[7]);
		}
		shapes.end();
		Gdx.gl.glDisable(GL20.GL_BLEND);
	}

	/** Un anneau de plus en plus sombre autour d'Edward, puis le noir jusqu'aux bords de l'écran. */
	private void drawDistance(Vector2 eye) {
		float edge = radius + FLICKER * MathUtils.sin(time * FLICKER_SPEED);
		Color clear = new Color(0, 0, 0, 0);
		Color dark = new Color(0, 0, 0, darkness);
		drawRing(eye, edge * CLEAR_PART, edge, clear, dark);
		drawRing(eye, edge, FAR, dark, dark);
	}

	/** Un anneau qui passe d'une couleur à l'autre, du bord intérieur au bord extérieur. */
	private void drawRing(Vector2 center, float inner, float outer, Color innerColor, Color outerColor) {
		for (int i = 0; i < SLICES; i++) {
			Vector2 from = new Vector2(1, 0).rotateDeg(i * 360f / SLICES);
			Vector2 to = new Vector2(1, 0).rotateDeg((i + 1) * 360f / SLICES);
			float x1 = center.x + from.x * inner, y1 = center.y + from.y * inner;
			float x2 = center.x + to.x * inner, y2 = center.y + to.y * inner;
			float x3 = center.x + to.x * outer, y3 = center.y + to.y * outer;
			float x4 = center.x + from.x * outer, y4 = center.y + from.y * outer;
			shapes.triangle(x1, y1, x2, y2, x3, y3, innerColor, innerColor, outerColor);
			shapes.triangle(x1, y1, x3, y3, x4, y4, innerColor, outerColor, outerColor);
		}
	}

	@Override
	public void dispose() {
		shapes.dispose();
	}
}
