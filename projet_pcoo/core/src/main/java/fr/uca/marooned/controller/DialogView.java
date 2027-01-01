package fr.uca.marooned.controller;

import java.util.List;

/** Ce que DialogueController attend de l'affichage, sans savoir comment il dessine. */
public interface DialogView {
    /** Affiche la première réplique. */
    void open(String speaker, List<String> lines);

    /** Affiche une question, avec les touches pour accepter ou refuser. */
    void ask(String speaker, String question);

    /** Affiche une question et ses réponses, numérotées à partir de 1. */
    void choose(String speaker, String question, List<String> answers);

    /** Réplique suivante, ou fermeture après la dernière. */
    void advance();

    boolean isOpen();
}
