package fr.uca.marooned.model;

import java.util.List;

/** Ce qui reste caché tant que ses gardiens sont en vie. */
public interface Guarded {
    /** Identifiants Tiled des monstres qui le gardent. */
    List<String> getGuardIds();

    boolean isRevealed();

    /** Le fait apparaître, pour de bon. */
    void reveal();
}
