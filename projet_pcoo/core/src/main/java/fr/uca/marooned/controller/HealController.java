package fr.uca.marooned.controller;

import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;

/** Gère la touche F : Edward mange une noix de coco pour se soigner. */
public class HealController {
    // La carte de départ a 4 noix de coco et Barnaby en veut 3 : une seule est en trop
    private static final int SPARE_COCONUTS = 1;

    private final DialogueController dialogues; // pour expliquer un refus
    private int eaten; // noix de coco déjà mangées

    public HealController(DialogueController dialogues) {
        this.dialogues = dialogues;
    }

    /** Mange une noix de coco. Sans effet si Edward n'en a pas ou si sa vie est pleine. */
    public void eatCoconut(Player player) {
        if (!player.hasItem(NPC.COCONUT_ITEM_ID) || player.getHp() >= player.getMaxHp()) {
            return;
        }
        if (mustKeep(player)) {
            dialogues.say("Edward", "Je devrais peut-être les garder...");
        } else if (player.useItem(NPC.COCONUT_ITEM_ID)) { // le modèle retire la noix et rend la vie
            eaten++;
        }
    }

    /**
     * Vrai si les noix restantes doivent servir à l'échange avec Barnaby, sinon la partie serait bloquée.
     * Avoir le coutelas prouve que l'échange est déjà fait.
     */
    private boolean mustKeep(Player player) {
        return eaten >= SPARE_COCONUTS && !player.hasItem(Player.CUTLASS_ITEM_ID);
    }
}
