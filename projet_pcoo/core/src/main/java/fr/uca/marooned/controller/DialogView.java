package fr.uca.marooned.controller;

import java.util.List;

/** Ce que DialogueController attend de l'affichage, sans savoir comment il dessine. */
public interface DialogView {
    /** Affiche la première réplique. */
    void open(String speaker, List<String> lines);

    /** Réplique suivante, ou fermeture après la dernière. */
    void advance();

    boolean isOpen();
}
