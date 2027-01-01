package fr.uca.marooned.view;

import fr.uca.marooned.model.Door;

import java.util.HashMap;
import java.util.Map;

/** Choisit l'image d'une porte : fermée, en train de s'ouvrir, ou ouverte. */
public class DoorAnimation {
	static final float DURATION = 0.6f; // temps pour s'ouvrir, en secondes

	private final int frameCount; // de la porte fermée à la porte grande ouverte
	private final Map<Door, Float> openTimes = new HashMap<>(); // depuis quand chaque porte est ouverte

	public DoorAnimation(int frameCount) {
		this.frameCount = frameCount;
	}

	/** Numéro de l'image à dessiner : 0 = fermée, la dernière = ouverte. */
	public int getFrame(Door door, float delta) {
		if (!door.isOpen()) {
			openTimes.put(door, 0f);
			return 0;
		}
		// Jamais vue fermée : elle était déjà ouverte en arrivant sur la carte, donc pas d'animation
		float time = Math.min(openTimes.getOrDefault(door, DURATION) + delta, DURATION);
		openTimes.put(door, time);
		return Math.round(time / DURATION * (frameCount - 1));
	}

	/** Oublie les portes de la carte précédente. */
	public void clear() {
		openTimes.clear();
	}
}
