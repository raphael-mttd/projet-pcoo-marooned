package fr.uca.marooned.view;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;

/** Une rafale de vent : une traînée qui avance le long d'une ligne ondulée, avec parfois une boucle au milieu. */
public class Gust {
	static final float SPEED = 320; // en pixels par seconde
	private static final float STEP = 2; // distance entre deux points de la ligne, en pixels
	private static final float TRAIL = 180; // longueur de la traînée visible
	private static final float WAVE_LENGTH = 220; // longueur d'une ondulation
	private static final float WAVE_ANGLE = 16; // pente des ondulations, en degrés
	private static final float LOOP_RADIUS = 13;

	private final List<Vector2> path = new ArrayList<>();
	private float time; // temps écoulé depuis le départ

	/** Prépare la ligne, de gauche à droite. length : sa longueur, sans compter la boucle. */
	public Gust(float x, float y, float length, boolean looping) {
		Vector2 point = new Vector2(x, y);
		int loopAt = looping ? (int) (length / 2 / STEP) : -1;
		for (int i = 0; i < length / STEP; i++) {
			float angle = WAVE_ANGLE * MathUtils.sinDeg(360 * i * STEP / WAVE_LENGTH);
			if (i == loopAt) {
				addLoop(point, angle);
			}
			advance(point, angle);
		}
	}

	public void update(float delta) {
		time += delta;
	}

	/** Vrai quand toute la traînée a disparu au bout de la ligne. */
	public boolean isOver() {
		return time * SPEED > path.size() * STEP + TRAIL;
	}

	public List<Vector2> getPath() {
		return path;
	}

	/** Force de la traînée à ce point de la ligne : 0 (invisible) aux deux bouts, 1 au milieu. */
	public float getStrength(int index) {
		float behind = time * SPEED - index * STEP; // distance entre la tête de la traînée et ce point
		return behind < 0 || behind > TRAIL ? 0 : MathUtils.sinDeg(180 * behind / TRAIL);
	}

	/** Un tour complet vers le haut, en partant dans cette direction. */
	private void addLoop(Vector2 point, float angle) {
		int steps = Math.round(MathUtils.PI2 * LOOP_RADIUS / STEP);
		for (int i = 0; i < steps; i++) {
			advance(point, angle + 360f * i / steps);
		}
	}

	private void advance(Vector2 point, float angle) {
		path.add(new Vector2(point));
		point.add(STEP * MathUtils.cosDeg(angle), STEP * MathUtils.sinDeg(angle));
	}
}
