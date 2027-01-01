package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Guarded;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Monster;
import java.util.ArrayList;
import java.util.List;

/** Fait apparaître ce qui est gardé (objets, corde), une fois tous leurs gardiens vaincus. */
public class RewardController {
    private static final float DURATION = 0.6f; // durée de l'apparition, en secondes

    private List<Entity> entities = List.of(); // tout ce qu'il y a sur la carte
    private List<Entity> appearing = List.of(); // ce qui vient d'apparaître, ensemble
    private float time; // temps écoulé depuis leur apparition

    /** À appeler à chaque changement de carte. Ce qui était déjà gagné est là tout de suite, sans effet. */
    public void enterMap(List<Entity> entities) {
        this.entities = entities;
        checkGuards();
        revealWonItems();
        appearing = List.of();
    }

    /** Appelée à chaque image. */
    public void update(float delta) {
        time += delta;
        revealWonItems();
    }

    /** Avancée de l'apparition de cet objet, de 0 à 1 (1 : il est posé, sans effet). */
    public float getProgress(Entity item) {
        return appearing.contains(item) ? Math.min(time / DURATION, 1) : 1;
    }

    private void revealWonItems() {
        List<Entity> won = new ArrayList<>();
        for (Entity entity : entities) {
            if (entity instanceof Guarded guarded && !guarded.isRevealed() && isWon(guarded)) {
                guarded.reveal();
                won.add(entity);
                if (entity instanceof GuardedItem item && item.isDropped()) {
                    drop(item);
                }
            }
        }
        if (!won.isEmpty()) {
            appearing = won;
            time = 0;
        }
    }

    /** Pose l'objet aux pieds de son gardien (le premier de la liste s'il y en a plusieurs). */
    private void drop(GuardedItem item) {
        Monster guard = findGuard(item.getGuardIds().get(0));
        item.setPosition(guard.getX() + (guard.getWidth() - item.getWidth()) / 2, guard.getY());
    }

    /** Une erreur dans Tiled rendrait l'objet introuvable et le jeu impossible à finir : on la signale tout de suite. */
    private void checkGuards() {
        for (Entity entity : entities) {
            if (entity instanceof Guarded guarded) {
                for (String guardId : guarded.getGuardIds()) {
                    if (findGuard(guardId) == null) {
                        throw new IllegalStateException("L'objet d'id " + entity.getId()
                                + " est gardé par le monstre " + guardId + ", qui n'est pas sur la carte");
                    }
                }
            }
        }
    }

    private boolean isWon(Guarded guarded) {
        for (String guardId : guarded.getGuardIds()) {
            if (findGuard(guardId).isAlive()) {
                return false;
            }
        }
        return true;
    }

    /** Le monstre qui a cet identifiant, ou null. */
    private Monster findGuard(String guardId) {
        for (Entity entity : entities) {
            if (entity instanceof Monster monster && monster.getId().equals(guardId)) {
                return monster;
            }
        }
        return null;
    }
}
