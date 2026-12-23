package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.ui.DialogBox;
import fr.uca.marooned.model.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/** Choisit ce que dit un PNJ et retient où en est la conversation. */
public class DialogueController {
    private final Map<String, NpcDialogue> dialogues; // le contenu de dialogues.json
    private final DialogBox box; // l'affichage
    // Prochaine séquence à jouer pour chaque PNJ
    private final Map<String, String> progress = new HashMap<>();
	private static final String ENDING_ID = "quest_complete"; // séquence qui termine le jeu
	private boolean endingPlayed; // la séquence de fin a été ouverte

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


    /** Ouvre la séquence du PNJ et note la suivante pour la prochaine fois. */
	public void talkTo(NPC npc, Player player) {
	    NpcDialogue dialogue = dialogues.get(npc.getDialogueId());
	    if (dialogue == null || dialogue.getSequences().isEmpty()) {
	        return;
	    }
	    DialogueSequence sequence = chooseSequence(npc, dialogue, player);
	    if (sequence == null) {
	        return;
	    }
	    box.open(npc.getDisplayName(), sequence.getLines());
	    endingPlayed = ENDING_ID.equals(sequence.getId());
	    if (sequence.getNextSequenceId() != null && !sequence.getNextSequenceId().isBlank()) {
	        progress.put(npc.getNpcId(), sequence.getNextSequenceId());
	    }
	}
	
	/** Vrai quand la dernière conversation du jeu a été lue jusqu'au bout. */
	public boolean isStoryFinished() {
	    return endingPlayed && !isTalking();
	}
	
	/** D'abord une séquence dont Edward a tous les objets, sinon celle où on en était. */
	private DialogueSequence chooseSequence(NPC npc, NpcDialogue dialogue, Player player) {
	    for (DialogueSequence sequence : dialogue.getSequences()) {
	        if (!sequence.getRequiredItems().isEmpty() && hasAll(player, sequence.getRequiredItems())) {
	            return sequence;
	        }
	    }
	    String firstId = dialogue.getSequences().get(0).getId();
	    return dialogue.getSequence(progress.getOrDefault(npc.getNpcId(), firstId));
	}
	
	private boolean hasAll(Player player, List<String> itemIds) {
	    for (String itemId : itemIds) {
	        if (!player.hasItem(itemId)) {
	            return false;
	        }
	    }
	    return true;
	}
}
