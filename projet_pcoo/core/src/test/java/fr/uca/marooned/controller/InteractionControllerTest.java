package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.model.Campfire;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.Portal;
import fr.uca.marooned.model.Sign;
import fr.uca.marooned.model.WorldItem;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class InteractionControllerTest {
    // Edward occupe x de 0 à 16 ; sa portée va 12 pixels plus loin, jusqu'à 28
    private final Player player = new Player("edward", 0, 0, 16, 24, 100, 150);
    private final FakeDialogView view = new FakeDialogView();
    private final DialogueController dialogues = new DialogueController(Map.of("barnaby",
            new NpcDialogue("barnaby", "Barnaby", "", List.of(
                    new DialogueSequence("intro", List.of("Bonjour"), "next", List.of()),
                    new DialogueSequence("next", List.of("Encore toi"), null, List.of())))), view);

    @Test
    public void itemInReachIsPickedUpOnlyOnce() {
        InteractionController controller = controllerFor(item("coconut", 20));
        controller.update(player, false);
        assertEquals("E : Ramasser coconut", controller.getPrompt());
        assertFalse(player.hasItem("coconut")); // il faut appuyer sur E
        controller.update(player, true);
        controller.update(player, true);
        assertEquals(1, player.getItemQuantity("coconut"));
        assertNull(controller.getPrompt());
    }

    @Test
    public void itemOutOfReachIsIgnored() {
        InteractionController controller = controllerFor(item("coconut", 40));
        controller.update(player, true);
        assertNull(controller.getPrompt());
        assertFalse(player.hasItem("coconut"));
    }

    @Test
    public void nearestTargetIsChosen() {
        controllerFor(item("far", 27), item("near", 17)).update(player, true);
        assertTrue(player.hasItem("near"));
        assertFalse(player.hasItem("far"));
    }

    @Test
    public void lockedDoorNeedsItsKey() {
        Door door = new Door("d1", "d1", 20, 0, 16, 24, true, "key", true);
        InteractionController controller = controllerFor(door);
        controller.update(player, true);
        assertNull(controller.getOpenedDoor());
        assertEquals("Il faut : key", view.getLine());

        controller.update(player, true); // ferme le message
        player.addItem("key", 1);
        controller.update(player, true);
        assertSame(door, controller.getOpenedDoor());
        assertFalse(player.hasItem("key")); // la clé est utilisée
        controller.update(player, false);
        assertNull(controller.getOpenedDoor()); // signalée une seule fois
    }

    @Test
    public void automaticPortalWorksOnContactOnly() {
        Portal portal = new Portal("p1", 20, 0, 16, 24, "grotte.tmx", "start", false);
        InteractionController controller = controllerFor(portal);
        controller.update(player, true); // à portée, mais pas dessus
        assertNull(controller.getUsedPortal());
        assertNull(controller.getPrompt());
        player.setPosition(10, 0);
        controller.update(player, false);
        assertSame(portal, controller.getUsedPortal());
    }

    @Test
    public void manualPortalWaitsForTheKey() {
        Portal portal = new Portal("p1", 0, 0, 16, 24, "grotte.tmx", "start", true);
        InteractionController controller = controllerFor(portal);
        controller.update(player, false);
        assertNull(controller.getUsedPortal());
        controller.update(player, true);
        assertSame(portal, controller.getUsedPortal());
    }

    @Test
    public void duringAConversationTheKeyOnlyAdvancesTheText() {
        InteractionController controller = controllerFor(barnaby(), item("coconut", 26));
        controller.update(player, true);
        assertTrue(dialogues.isTalking());
        controller.update(player, true);
        assertFalse(dialogues.isTalking());
        assertFalse(player.hasItem("coconut"));
    }

    @Test
    public void signShowsItsText() {
        InteractionController controller = controllerFor(new Sign("s1", "Attention aux crabes", 17, 0, 24, 16));
        controller.update(player, false);
        assertEquals("E : Lire le panneau", controller.getPrompt());
        controller.update(player, true);
        assertEquals("Attention aux crabes", view.getLine());
        controller.update(player, true); // ferme le message
        assertFalse(view.isOpen());
        controller.update(player, true); // on peut le relire
        assertTrue(view.isOpen());
    }

    @Test
    public void campfireHealsAndIsReportedOnlyOnce() {
        InteractionController controller = controllerFor(new Campfire("f1", 17, 0, 24, 16));
        player.takeDamage(40);
        controller.update(player, false);
        assertEquals("E : Se reposer", controller.getPrompt());
        assertFalse(controller.hasRested());
        controller.update(player, true);
        assertTrue(controller.hasRested());
        assertEquals(player.getMaxHp(), player.getHp());
        controller.update(player, true); // ferme le message
        assertFalse(controller.hasRested());
    }

    @Test
    public void barnabyIntroducesHimselfBeforeOfferingTheTrade() {
        player.addItem("coconut", 3);
        InteractionController controller = controllerFor(barnaby());
        controller.update(player, true);
        assertEquals("Bonjour", view.getLine());
        assertEquals(3, player.getItemQuantity("coconut")); // rien n'est échangé sans demander
    }

    @Test
    public void acceptedTradeGivesKeyAndCutlassOnlyOnce() {
        InteractionController controller = meetBarnabyWithCoconuts(4);
        controller.update(player, true);
        assertTrue(view.getLine().endsWith("?"));
        assertFalse(player.hasItem("bone_key"));
        controller.update(player, true); // oui
        assertTrue(view.getLine().startsWith("Marché conclu"));
        assertEquals(1, player.getItemQuantity("coconut"));
        assertEquals(1, player.getItemQuantity("bone_key"));
        assertEquals(1, player.getItemQuantity("cutlass"));

        player.addItem("coconut", 3);
        controller.update(player, true); // ferme le message
        controller.update(player, true);
        assertEquals("Encore toi", view.getLine()); // plus de proposition
    }

    @Test
    public void refusedTradeKeepsCoconutsAndIsOfferedAgain() {
        InteractionController controller = meetBarnabyWithCoconuts(3);
        controller.update(player, true);
        dialogues.refuse();
        assertEquals("Encore toi", view.getLine()); // la conversation habituelle continue
        assertEquals(3, player.getItemQuantity("coconut"));
        assertFalse(player.hasItem("bone_key"));
        controller.update(player, true); // ferme le message
        controller.update(player, true);
        assertTrue(view.getLine().endsWith("?"));
    }

    @Test
    public void noTradeWithoutEnoughCoconuts() {
        InteractionController controller = meetBarnabyWithCoconuts(2);
        controller.update(player, true);
        assertEquals("Encore toi", view.getLine());
        assertEquals(2, player.getItemQuantity("coconut"));
    }

    @Test
    public void barnabyGivesHintsForMissingPartsAfterTheTrade() {
        DialogueController talks = new DialogueController(Map.of("barnaby_hints",
                new NpcDialogue("barnaby_hints", "Barnaby", "", List.of(
                        new DialogueSequence("plank", List.of("Un crabe"), null, List.of()),
                        new DialogueSequence("sail", List.of("Au sud"), null, List.of()),
                        new DialogueSequence("compass", List.of("La montagne"), null, List.of())))), view);
        NPC barnaby = barnaby();
        InteractionController controller = new InteractionController(List.of(barnaby), Map.of(), talks);
        controller.update(player, true);
        assertFalse(view.isOpen()); // pas d'indice avant l'échange

        player.addItem("coconut", 3);
        barnaby.interact(player);
        player.addItem("sail", 1); // déjà trouvée : plus proposée
        controller.update(player, true);
        assertEquals(List.of("plank", "compass"), view.getAnswers());
        controller.update(player, true); // E ne choisit rien
        talks.choose(3); // n'existe pas
        assertTrue(view.getLine().endsWith("?"));
        talks.choose(2);
        assertEquals("La montagne", view.getLine());
        controller.update(player, true);
        assertFalse(view.isOpen());

        controller.update(player, true);
        talks.refuse(); // partir sans indice
        assertFalse(view.isOpen());
        talks.choose(1); // trop tard, la question est fermée
        assertFalse(view.isOpen());
    }

    /** Edward a déjà écouté Barnaby se présenter, puis il a trouvé des noix de coco. */
    private InteractionController meetBarnabyWithCoconuts(int quantity) {
        InteractionController controller = controllerFor(barnaby());
        controller.update(player, true);
        controller.update(player, true); // ferme le message
        player.addItem("coconut", quantity);
        return controller;
    }

    private static NPC barnaby() {
        return new NPC("n1", "barnaby", "Barnaby", "barnaby", 17, 0, 16, 24, null);
    }

    private InteractionController controllerFor(Entity... entities) {
        return new InteractionController(List.of(entities), Map.of(), dialogues);
    }

    private static WorldItem item(String itemId, float x) {
        return new WorldItem(itemId, itemId, 1, false, x, 0, 16, 16);
    }
}
