package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.ui.DialogBox;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/** Choisit ce que dit un PNJ et retient où en est la conversation. */
public class DialogueController {
    private final Map<String, NpcDialogue> dialogues; // le contenu de dialogues.json
    private final DialogBox box; // l'affichage
    // Prochaine séquence à jouer pour chaque PNJ
    private final Map<String, String> progress = new HashMap<>();

    public DialogueController(Map<String, NpcDialogue> dialogues, DialogBox box) {
        this.dialogues = dialogues;
        this.box = box;
    }

    public boolean isTalking() {
        return box.isOpen();
    }

    /** Réplique suivante, ou fermeture après la dernière. */
    public void advance() {
        box.advance();
    }

    /** Affiche un simple message, sans PNJ. */
	public void say(String title, String text) {
	    box.open(title, List.of(text));
	}


    /** Ouvre la séquence en cours du PNJ et note la suivante pour la prochaine fois. */
    public void talkTo(NPC npc) {
        NpcDialogue dialogue = dialogues.get(npc.getDialogueId());
        if (dialogue == null || dialogue.getSequences().isEmpty()) {
            return;
        }
        String id = progress.getOrDefault(npc.getNpcId(), dialogue.getSequences().get(0).getId());
        DialogueSequence sequence = dialogue.getSequence(id);
        if (sequence == null) {
            return;
        }
        box.open(npc.getDisplayName(), sequence.getLines());
        if (sequence.getNextSequenceId() != null && !sequence.getNextSequenceId().isBlank()) {
            progress.put(npc.getNpcId(), sequence.getNextSequenceId());
        }
    }
}
