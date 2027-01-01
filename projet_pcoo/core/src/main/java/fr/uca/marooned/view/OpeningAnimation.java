package fr.uca.marooned.view;

import fr.uca.marooned.model.Entity;

import java.util.HashMap;
import java.util.Map;

/** Ouverture progressive d'une porte ou d'une grille. */
public class OpeningAnimation {
	static final float DURATION = 0.6f; // temps pour s'ouvrir, en secondes

	private final Map<Entity, Float> openTimes = new HashMap<>(); // depuis quand chaque passage est ouvert

	/** Avancement de l'ouverture : 0 = fermé, 1 = grand ouvert. */
	public float getProgress(Entity passage, boolean open, float delta) {
		if (!open) {
			openTimes.put(passage, 0f);
			return 0;
		}
		// Jamais vu fermé : il était déjà ouvert en arrivant sur la carte, donc pas d'animation
		float time = Math.min(openTimes.getOrDefault(passage, DURATION) + delta, DURATION);
		openTimes.put(passage, time);
		return time / DURATION;
	}

	/** Oublie les passages de la carte précédente. */
	public void clear() {
		openTimes.clear();
	}
}
