package fr.uca.marooned.controller;

import java.util.List;

/** Ce que DialogueController attend de l'affichage, sans savoir comment il dessine. */
public interface DialogView {
    /** Affiche la première réplique. */
    void open(String speaker, List<String> lines);

    /** Affiche une question, avec les touches pour accepter ou refuser. */
    void ask(String speaker, String question);

    /** Réplique suivante, ou fermeture après la dernière. */
    void advance();

    boolean isOpen();
}
