package fr.uca.marooned.engine.io;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Représentation immuable de l'ensemble des dialogues d'un PNJ chargée depuis
 * un fichier JSON (ex. {@code assets/data/dialogues.json}).
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
public final class NpcDialogue {

    private final String npcId;
    private final String displayName;
    private final String title;
    private final List<DialogueSequence> sequences;
    private final Map<String, DialogueSequence> sequencesById;

    /**
     * Construit la définition complète des dialogues d'un PNJ.
     *
     * @param npcId       identifiant unique du PNJ (ex. {@code "barnaby"})
     * @param displayName nom affiché dans l'interface de dialogue
     * @param title       titre ou rôle descriptif du PNJ
     * @param sequences   liste ordonnée des séquences de dialogue du PNJ
     */
    public NpcDialogue(String npcId,
                       String displayName,
                       String title,
                       List<DialogueSequence> sequences) {
        this.npcId = npcId;
        this.displayName = displayName;
        this.title = title != null ? title : "";
        if (sequences == null || sequences.isEmpty()) {
            this.sequences = Collections.emptyList();
            this.sequencesById = Collections.emptyMap();
        } else {
            this.sequences = Collections.unmodifiableList(new ArrayList<>(sequences));
            Map<String, DialogueSequence> index = new LinkedHashMap<>();
            for (DialogueSequence sequence : sequences) {
                index.put(sequence.getId(), sequence);
            }
            this.sequencesById = Collections.unmodifiableMap(index);
        }
    }

    /**
     * Retourne l'identifiant unique du PNJ.
     *
     * @return l'identifiant du PNJ
     */
    public String getNpcId() {
        return npcId;
    }

    /**
     * Retourne le nom affiché du PNJ.
     *
     * @return le nom affiché
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Retourne le titre ou la fonction du PNJ.
     *
     * @return le titre du PNJ
     */
    public String getTitle() {
        return title;
    }

    /**
     * Retourne une liste non modifiable des séquences de dialogue du PNJ.
     *
     * @return la liste ordonnée des séquences
     */
    public List<DialogueSequence> getSequences() {
        return sequences;
    }

    /**
     * Retourne une vue non modifiable des séquences indexées par leur identifiant.
     *
     * @return la table d'indexation des séquences
     */
    public Map<String, DialogueSequence> getSequencesById() {
        return sequencesById;
    }

    /**
     * Recherche une séquence de dialogue à partir de son identifiant.
     *
     * @param sequenceId l'identifiant de la séquence recherchée
     * @return la séquence correspondante, ou {@code null} si elle n'existe pas
     */
    public DialogueSequence getSequence(String sequenceId) {
        return sequencesById.get(sequenceId);
    }
}
