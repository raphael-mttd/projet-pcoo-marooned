package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.List;

/** Choisit ce que dit un PNJ et retient où en est la conversation. */
public class DialogueController {
    private final Map<String, NpcDialogue> dialogues; // le contenu de dialogues.json et de hints.json
    private final DialogView box; // l'affichage
    // Prochaine séquence à jouer pour chaque PNJ
    private final Map<String, String> progress = new HashMap<>();
    private static final String ENDING_ID = "quest_complete"; // séquence qui termine le jeu
    private boolean endingPlayed; // la séquence de fin a été ouverte
    private Runnable onAccept; // ce que fait le oui, ou null s'il n'y a pas de question
    private Runnable onRefuse; // ce que fait le non
    private List<Runnable> choices = List.of(); // ce que fait chaque réponse numérotée, vide s'il n'y en a pas
    private static final String HINTS = "_hints"; // dans hints.json, les indices d'un PNJ : son identifiant + « _hints »

    public DialogueController(Map<String, NpcDialogue> dialogues, DialogView box) {
        this.dialogues = dialogues;
        this.box = box;
    }

    /** Où en sont les conversations, pour la photo d'un feu de camp. */
    public record State(Map<String, String> progress, boolean endingPlayed) {
        public State {
            progress = Map.copyOf(progress);
        }
    }

    public State save() {
        return new State(progress, endingPlayed);
    }

    public void restore(State state) {
        progress.clear();
        progress.putAll(state.progress());
        endingPlayed = state.endingPlayed();
    }

    public boolean isTalking() {
        return box.isOpen();
    }

    /** Réplique suivante, ou fermeture après la dernière. Devant une question, c'est un oui.
     * Devant des réponses numérotées, il faut en choisir une. */
    public void advance() {
        if (!choices.isEmpty()) {
            return;
        }
        if (onAccept != null) {
            answer(onAccept);
        } else {
            box.advance();
        }
    }

    /** Répond non à la question en cours. Sans question, ne fait rien. */
    public void refuse() {
        if (onRefuse != null) {
            answer(onRefuse);
        }
    }

    /** Choisit la réponse numéro 1, 2, 3... Sans effet si elle n'existe pas. */
    public void choose(int number) {
        if (number >= 1 && number <= choices.size()) {
            answer(choices.get(number - 1));
        }
    }

    /** Pose une question à réponses numérotées. actions.get(0) est ce que fait la réponse 1. Refuser ferme la question. */
    public void askChoice(String speaker, String question, List<String> answers, List<Runnable> actions) {
        choices = List.copyOf(actions);
        onRefuse = () -> { };
        box.choose(speaker, question, answers);
    }

    /** Les indices de ce PNJ pour les pièces qui manquent à Edward. L'id de chaque séquence est celui de la pièce. */
    public List<DialogueSequence> hintsFor(NPC npc, Player player) {
        NpcDialogue hints = dialogues.get(npc.getDialogueId() + HINTS);
        return hints == null ? List.of()
                : hints.getSequences().stream().filter(hint -> !player.hasItem(hint.getId())).toList();
    }

    /** Pose une question, et retient ce qu'il faudra faire selon la réponse. */
    public void ask(String speaker, String question, Runnable onAccept, Runnable onRefuse) {
        this.onAccept = onAccept;
        this.onRefuse = onRefuse;
        box.ask(speaker, question);
    }

    /** Ferme la question avant d'agir, car la réponse peut ouvrir un autre texte. */
    private void answer(Runnable action) {
        onAccept = null;
        onRefuse = null;
        choices = List.of();
        box.advance();
        action.run();
    }

    /** Vrai si ce PNJ a déjà parlé à Edward. */
    public boolean hasMet(NPC npc) {
        return progress.containsKey(npc.getNpcId());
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
