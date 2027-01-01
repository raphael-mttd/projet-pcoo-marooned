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

/** Dans une grotte sombre, assombrit ce qu'Edward ne voit pas : derrière les murs, et trop loin de sa lumière. */
public class SightRenderer implements Disposable {
	private static final float BARE_RADIUS = 95; // portée de sa vue sans torche, en pixels
	private static final float BARE_DARKNESS = 0.97f; // noirceur au-delà, de 0 à 1
	private static final float TORCH_RADIUS = 270;
	private static final float TORCH_DARKNESS = 0.85f;
	private static final float CLEAR_PART = 0.35f; // partie du rayon où l'on voit parfaitement
	private static final float CHANGE_SPEED = 4; // vitesse à laquelle la lumière change
	private static final float FLICKER = 4; // la flamme fait bouger le bord de la lumière
	private static final float FLICKER_SPEED = 9;
	private static final float VEIL = 0.65f; // noirceur de ce qui est derrière un mur, de 0 (visible) à 1 (noir)
	private static final float FACE_SHADE = 0.75f; // la face d'un mur s'assombrit plus vite que le sol, de 0 à 1
	private static final float FACE_STEP = 16; // une face est assombrie par bandes de cette largeur
	private static final float GRAZING = 12; // à cette distance sous un mur, on voit bien sa face
	private static final float FAR = 2000; // plus loin que les bords de l'écran
	private static final int SLICES = 48; // le cercle de lumière est découpé en parts

	private final ShapeRenderer shapes = new ShapeRenderer();
	private ShadowCaster shadows; // les ombres des murs de la carte affichée
	private final Vector2 eye = new Vector2(); // d'où regarde Edward
	private List<float[]> hidden = List.of(); // ce que les murs lui cachent en ce moment
	private float radius = BARE_RADIUS;
	private float darkness = BARE_DARKNESS;
	private float time;

	/** À appeler à chaque changement de carte. */
	public void setWalls(List<Rectangle> walls) {
		shadows = new ShadowCaster(walls);
	}

	/** Calcule ce qu'Edward voit depuis cet endroit. À appeler à chaque image, avant de dessiner. */
	public void lookFrom(Vector2 position) {
		eye.set(position);
		hidden = shadows.shadowsFrom(eye);
	}

	/** Vrai si cette zone est entièrement derrière des murs. */
	public boolean isHidden(Rectangle zone) {
		return ShadowCaster.covers(hidden, zone);
	}

	/** Fait grandir ou baisser la lumière petit à petit. Une salle éclairée n'a pas de noir au loin. */
	public void update(boolean hasTorch, boolean inLitRoom, float delta) {
		time += delta;
		float change = Math.min(CHANGE_SPEED * delta, 1);
		float targetDarkness = hasTorch ? TORCH_DARKNESS : BARE_DARKNESS;
		radius = MathUtils.lerp(radius, hasTorch ? TORCH_RADIUS : BARE_RADIUS, change);
		darkness = MathUtils.lerp(darkness, inLitRoom ? 0 : targetDarkness, change);
	}

	/** Assombrit ce qui est loin, puis pose un voile sur ce qui est derrière les murs. */
	public void render(Matrix4 projection) {
		Gdx.gl.glEnable(GL20.GL_BLEND);
		Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
		shapes.setProjectionMatrix(projection);
		shapes.begin(ShapeRenderer.ShapeType.Filled);
		drawDistance();
		shapes.flush();
		startDrawingOnce();
		shapes.setColor(0, 0, 0, VEIL);
		for (float[] q : hidden) {
			shapes.triangle(q[0], q[1], q[2], q[3], q[4], q[5]);
			shapes.triangle(q[0], q[1], q[4], q[5], q[6], q[7]);
		}
		drawFaces();
		shapes.end();
		Gdx.gl.glDisable(GL20.GL_DEPTH_TEST);
		Gdx.gl.glDisable(GL20.GL_BLEND);
	}

	/** À partir d'ici, chaque pixel n'est dessiné qu'une fois : sinon le voile serait plus sombre là où deux ombres se
	 * croisent. On se sert du test de profondeur, qui refuse ce qui n'est pas plus près que ce qui est déjà dessiné. */
	private void startDrawingOnce() {
		Gdx.gl.glDepthMask(true);
		Gdx.gl.glClear(GL20.GL_DEPTH_BUFFER_BIT);
		Gdx.gl.glEnable(GL20.GL_DEPTH_TEST);
		Gdx.gl.glDepthFunc(GL20.GL_LESS);
	}

	/** Un anneau de plus en plus sombre autour d'Edward, puis le noir jusqu'aux bords de l'écran. */
	private void drawDistance() {
		float edge = radius + FLICKER * MathUtils.sin(time * FLICKER_SPEED);
		Color clear = new Color(0, 0, 0, 0);
		Color dark = new Color(0, 0, 0, darkness);
		drawRing(edge * CLEAR_PART, edge, clear, dark);
		drawRing(edge, FAR, dark, dark);
	}

	/** Assombrit les faces des murs : de plus en plus avec la distance, et voilées si Edward n'est pas en dessous. */
	private void drawFaces() {
		for (Rectangle face : shadows.getFaces()) {
			float turnedAway = 1 - MathUtils.clamp((face.y - eye.y) / GRAZING, 0, 1);
			float right = face.x + face.width;
			for (float x = face.x; x < right; x += FACE_STEP) {
				float end = Math.min(x + FACE_STEP, right);
				Color from = faceShade(x, face.y, turnedAway);
				Color to = faceShade(end, face.y, turnedAway);
				shapes.rect(x, face.y, end - x, face.height, from, to, to, from);
			}
		}
	}

	/** Le noir à poser à cet endroit d'une face. turnedAway : 1 si Edward ne peut pas la voir. */
	private Color faceShade(float x, float y, float turnedAway) {
		float distance = Math.min(eye.dst(x, y) / radius, 1);
		return new Color(0, 0, 0, Math.max(VEIL * turnedAway, FACE_SHADE * darkness * distance));
	}

	/** Un anneau qui passe d'une couleur à l'autre, du bord intérieur au bord extérieur. */
	private void drawRing(float inner, float outer, Color innerColor, Color outerColor) {
		for (int i = 0; i < SLICES; i++) {
			Vector2 from = new Vector2(1, 0).rotateDeg(i * 360f / SLICES);
			Vector2 to = new Vector2(1, 0).rotateDeg((i + 1) * 360f / SLICES);
			float x1 = eye.x + from.x * inner, y1 = eye.y + from.y * inner;
			float x2 = eye.x + to.x * inner, y2 = eye.y + to.y * inner;
			float x3 = eye.x + to.x * outer, y3 = eye.y + to.y * outer;
			float x4 = eye.x + from.x * outer, y4 = eye.y + from.y * outer;
			shapes.triangle(x1, y1, x2, y2, x3, y3, innerColor, innerColor, outerColor);
			shapes.triangle(x1, y1, x3, y3, x4, y4, innerColor, outerColor, outerColor);
		}
	}

	@Override
	public void dispose() {
		shapes.dispose();
	}
}
