package fr.uca.marooned.controller;

import java.util.Map;

/**
 * Photo de la partie, prise à un feu de camp (patron Memento). Elle ne change plus une fois créée :
 * GameScreen la crée et la restaure, ScreenManager la garde sans regarder dedans.
 *
 * @param mapPath   la carte du feu de camp
 * @param x         position d'Edward
 * @param y         position d'Edward
 * @param inventory ses objets
 * @param worlds    l'état de chaque carte déjà visitée
 * @param dialogues où en sont les conversations
 * @param eaten     nombre de noix de coco déjà mangées
 */
public record GameState(String mapPath, float x, float y, Map<String, Integer> inventory,
                        Map<String, WorldState> worlds, DialogueController.State dialogues, int eaten) {

    /** Copie les tables : la suite de la partie ne doit pas modifier la photo. */
    public GameState {
        inventory = Map.copyOf(inventory);
        worlds = Map.copyOf(worlds);
    }
}
