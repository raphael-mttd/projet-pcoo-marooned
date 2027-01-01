package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Monster;
import java.util.List;

/** Fait apparaître les objets gardés, une fois tous leurs gardiens vaincus. */
public class RewardController {
    private static final float DURATION = 0.6f; // durée de l'apparition, en secondes

    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private GuardedItem appearing; // le dernier objet apparu, ou null
    private float time; // temps écoulé depuis son apparition

    /** À appeler à chaque changement de carte. Ce qui était déjà gagné est là tout de suite, sans effet. */
    public void enterMap(List<Entity> entities) {
        this.entities = entities;
        checkGuards();
        revealWonItems();
        appearing = null;
    }

    /** Appelée à chaque image. */
    public void update(float delta) {
        time += delta;
        revealWonItems();
    }

    /** Avancée de l'apparition de cet objet, de 0 à 1 (1 : il est posé, sans effet). */
    public float getProgress(Entity item) {
        return item == appearing ? Math.min(time / DURATION, 1) : 1;
    }

    private void revealWonItems() {
        for (Entity entity : entities) {
            if (entity instanceof GuardedItem item && !item.isRevealed() && isWon(item)) {
                item.reveal();
                appearing = item;
                time = 0;
            }
        }
    }

    /** Une erreur dans Tiled rendrait l'objet introuvable et le jeu impossible à finir : on la signale tout de suite. */
    private void checkGuards() {
        for (Entity entity : entities) {
            if (entity instanceof GuardedItem item) {
                item.getGuardIds().forEach(guardId -> findGuard(guardId, item));
            }
        }
    }

    private boolean isWon(GuardedItem item) {
        for (String guardId : item.getGuardIds()) {
            if (findGuard(guardId, item).isAlive()) {
                return false;
            }
        }
        return true;
    }

    private Monster findGuard(String guardId, GuardedItem item) {
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.getId().equals(guardId)) {
                return monster;
            }
        }
        throw new IllegalStateException("L'objet " + item.getItemId() + " (id " + item.getId()
                + ") est gardé par le monstre " + guardId + ", qui n'est pas sur la carte");
    }
}
