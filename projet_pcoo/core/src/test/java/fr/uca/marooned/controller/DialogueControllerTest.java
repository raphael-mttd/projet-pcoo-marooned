package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DialogueControllerTest {
    private final Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
    private final NPC barnaby = npc("barnaby");
    private final FakeDialogView view = new FakeDialogView();
    private final DialogueController dialogues = new DialogueController(Map.of("barnaby",
            new NpcDialogue("barnaby", "Barnaby", "", List.of(
                    new DialogueSequence("intro", List.of("Bonjour", "Aide-moi"), "waiting", List.of()),
                    new DialogueSequence("waiting", List.of("Alors ?"), null, List.of()),
                    new DialogueSequence("quest_complete", List.of("Merci !"), null, List.of("map", "key"))))),
            view);

    @Test
    public void linesAreReadInOrderThenTheBoxCloses() {
        dialogues.talkTo(barnaby, player);
        assertEquals("Barnaby", view.getSpeaker());
        assertEquals("Bonjour", view.getLine());
        dialogues.advance();
        assertEquals("Aide-moi", view.getLine());
        dialogues.advance();
        assertFalse(dialogues.isTalking());
    }

    @Test
    public void nextConversationContinuesTheStory() {
        dialogues.talkTo(barnaby, player);
        dialogues.talkTo(barnaby, player);
        assertEquals("Alors ?", view.getLine());
        dialogues.talkTo(barnaby, player); // pas de suite : il se répète
        assertEquals("Alors ?", view.getLine());
    }

    @Test
    public void questSequenceNeedsEveryItem() {
        player.addItem("map", 1);
        dialogues.talkTo(barnaby, player);
        assertEquals("Bonjour", view.getLine());
        player.addItem("key", 1);
        dialogues.talkTo(barnaby, player);
        assertEquals("Merci !", view.getLine());
    }

    @Test
    public void storyEndsOnlyWhenTheLastLineHasBeenRead() {
        player.addItem("map", 1);
        player.addItem("key", 1);
        assertFalse(dialogues.isStoryFinished());
        dialogues.talkTo(barnaby, player);
        assertFalse(dialogues.isStoryFinished());
        dialogues.advance();
        assertTrue(dialogues.isStoryFinished());
    }

    @Test
    public void questionRunsOnlyTheChosenAnswer() {
        List<String> answers = new ArrayList<>();
        dialogues.ask("Barnaby", "D'accord ?", () -> answers.add("oui"), () -> answers.add("non"));
        assertTrue(dialogues.isTalking());
        dialogues.advance();
        assertFalse(dialogues.isTalking());
        dialogues.refuse(); // la question est déjà fermée
        assertEquals(List.of("oui"), answers);

        dialogues.ask("Barnaby", "Et maintenant ?", () -> answers.add("oui"), () -> answers.add("non"));
        dialogues.refuse();
        dialogues.advance();
        assertEquals(List.of("oui", "non"), answers);
    }

    @Test
    public void refuseDoesNothingWithoutAQuestion() {
        dialogues.talkTo(barnaby, player);
        dialogues.refuse();
        assertEquals("Bonjour", view.getLine());
    }

    @Test
    public void restoredConversationGoesBackToTheSavedPoint() {
        DialogueController.State start = dialogues.save();
        dialogues.talkTo(barnaby, player);
        while (dialogues.isTalking()) {
            dialogues.advance();
        }
        assertTrue(dialogues.hasMet(barnaby));
        dialogues.restore(start);
        assertFalse(dialogues.hasMet(barnaby));
        dialogues.talkTo(barnaby, player);
        assertEquals("Bonjour", view.getLine());
    }

    @Test
    public void npcWithoutDialogueSaysNothing() {
        dialogues.talkTo(npc("parrot"), player);
        assertFalse(dialogues.isTalking());
    }

    private static NPC npc(String id) {
        return new NPC(id, id, "Barnaby", id, 0, 0, 16, 24, null);
    }
}
