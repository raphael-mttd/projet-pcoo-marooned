package fr.uca.marooned.controller;

import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;

/** Gère la touche F : Edward mange une noix de coco pour se soigner. */
public class HealController {
    // La carte de départ a 4 noix de coco et Barnaby en veut 3 : on peut toujours en manger une, même avant d'en avoir 3
    private static final int SPARE_COCONUTS = 1;

    private static final float GLOW = 0.4f; // durée pendant laquelle Edward est vert, en secondes
    private static final float NUMBER = 0.8f; // durée d'affichage des points de vie rendus

    private final DialogueController dialogues; // pour expliquer un refus
    private int eaten; // noix de coco déjà mangées
    private int lastHeal; // points de vie rendus par la dernière noix
    private float sinceHeal = NUMBER; // temps écoulé depuis le dernier soin

    public HealController(DialogueController dialogues) {
        this.dialogues = dialogues;
    }

    /** Nombre de noix déjà mangées, pour la photo d'un feu de camp. */
    public int getEaten() {
        return eaten;
    }

    public void restore(int eaten) {
        this.eaten = eaten;
    }

    /** Appelée à chaque image : fait avancer l'effet du soin. */
    public void update(float delta) {
        sinceHeal += delta;
    }

    /** Vrai juste après un soin, pour teinter Edward en vert. */
    public boolean isGlowing() {
        return sinceHeal < GLOW;
    }

    /** Points de vie rendus par le dernier soin. */
    public int getLastHeal() {
        return lastHeal;
    }

    /** Avancée de l'affichage du soin, de 0 (début) à 1 (terminé). */
    public float getProgress() {
        return Math.min(sinceHeal / NUMBER, 1);
    }

    /** Mange une noix de coco. Sans effet si Edward n'en a pas ou si sa vie est pleine. */
    public void eatCoconut(Player player) {
        if (!player.hasItem(NPC.COCONUT_ITEM_ID) || player.getHp() >= player.getMaxHp()) {
            return;
        }
        int hpBefore = player.getHp();
        if (mustKeep(player)) {
            dialogues.say("Edward", "Je devrais peut-être les garder...");
        } else if (player.useItem(NPC.COCONUT_ITEM_ID)) { // le modèle retire la noix et rend la vie
            eaten++;
            lastHeal = player.getHp() - hpBefore; // moins que le soin prévu si la vie est presque pleine
            sinceHeal = 0;
        }
    }

    /**
     * Vrai si les noix restantes doivent servir à l'échange avec Barnaby, sinon la partie serait bloquée.
     * Celles qu'Edward a en plus des 3 demandées se mangent librement.
     * Avoir le coutelas prouve que l'échange est déjà fait.
     */
    private boolean mustKeep(Player player) {
        return eaten >= SPARE_COCONUTS && !player.hasItem(Player.CUTLASS_ITEM_ID)
                && player.getItemQuantity(NPC.COCONUT_ITEM_ID) <= NPC.BARNABY_REQUIRED_COCONUTS;
    }
}
