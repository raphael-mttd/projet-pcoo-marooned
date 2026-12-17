package fr.uca.marooned.engine.io;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Représentation immuable d'une séquence de dialogue d'un PNJ chargée depuis
 * un fichier JSON (ex. {@code assets/data/dialogues.json}).
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
public final class DialogueSequence {

    private final String id;
    private final List<String> lines;
    private final String nextSequenceId;
    private final List<String> requiredItems;

    /**
     * Construit une séquence de dialogue immuable.
     *
     * @param id             identifiant unique de la séquence pour ce PNJ
     * @param lines          liste ordonnée des répliques textuelles
     * @param nextSequenceId identifiant de la séquence suivante, ou {@code null} si absente
     * @param requiredItems  liste des identifiants d'objets requis pour déclencher cette séquence
     */
    public DialogueSequence(String id,
                            List<String> lines,
                            String nextSequenceId,
                            List<String> requiredItems) {
        this.id = id;
        this.lines = lines == null || lines.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(lines));
        this.nextSequenceId = nextSequenceId;
        this.requiredItems = requiredItems == null || requiredItems.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(requiredItems));
    }

    /**
     * Retourne l'identifiant unique de la séquence.
     *
     * @return l'identifiant de la séquence
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne une liste non modifiable des répliques de la séquence.
     *
     * @return les lignes de dialogue
     */
    public List<String> getLines() {
        return lines;
    }

    /**
     * Retourne l'identifiant de la séquence suivante s'il est défini.
     *
     * @return l'identifiant de la séquence suivante, ou {@code null}
     */
    public String getNextSequenceId() {
        return nextSequenceId;
    }

    /**
     * Retourne une liste non modifiable des identifiants d'objets requis
     * pour cette séquence.
     *
     * @return la liste des objets requis
     */
    public List<String> getRequiredItems() {
        return requiredItems;
    }
}
