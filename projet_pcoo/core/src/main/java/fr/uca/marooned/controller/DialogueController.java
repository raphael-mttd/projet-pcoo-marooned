package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.ui.DialogBox;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Gère les conversations entre le joueur et les PNJ. */
public class DialogueController {
    private static final float REACH = 12; // ==la portée pour parler

    private final List<Entity> entities; //liste des entites sur la map
    private final Map<String, NpcDialogue> dialogues; //le contenu de dialogue.json
    private final DialogBox box; //l'afichage
    // Prochaine séquence à jouer pour chaque PNJ
    private final Map<String, String> progress = new HashMap<>(); // "barnaby" -> "quest_briefing"
    private NPC nearby; // == le pnj a portéee OU null

    public DialogueController(List<Entity> entities, Map<String, NpcDialogue> dialogues, DialogBox box) {
        this.entities = entities;
        this.dialogues = dialogues;
        this.box = box;
    }

    public void update(Player player, boolean interact) {
        if (box.isOpen()) {
            if (interact) {
                box.advance();
            }
            return;
        }
        nearby = findNearbyNpc(player);
        if (interact && nearby != null) {
            talkTo(nearby);
        }
    }

    public boolean isTalking() { //pour bloquer edward
        return box.isOpen();
    }

    /** Texte d'aide à afficher, ou null si aucun PNJ n'est à portée. */
    public String getPrompt() {
        return nearby == null || box.isOpen() ? null : "E : " + nearby.getInteractionPrompt();
    }

    private NPC findNearbyNpc(Player player) {
        Rectangle reach = new Rectangle(player.getX() - REACH, player.getY() - REACH,
                player.getWidth() + 2 * REACH, player.getHeight() + 2 * REACH);
        for (Entity entity : entities) {
            if (entity instanceof NPC npc && npc.canInteract(player)
                    && reach.overlaps(new Rectangle(npc.getX(), npc.getY(), npc.getWidth(), npc.getHeight()))) {
                return npc;
            }
        }
        return null;
    }

    private void talkTo(NPC npc) { // barnaby -> quest_briefing -> quest_reminder -> quest_reminder -> ...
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
