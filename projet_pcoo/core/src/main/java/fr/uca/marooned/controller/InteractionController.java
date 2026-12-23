package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Interactable;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.WorldItem;

import java.util.List;
import java.util.Map;

/** Gère la touche E : trouve ce qui est à portée d'Edward et interagit avec. */
public class InteractionController {
    private static final float REACH = 12; // portée, en pixels

    private final List<Entity> entities; // tout ce qu'il y a sur la carte
    private final Map<String, ItemDefinition> items; // le contenu de items.json
    private final DialogueController dialogues;
    private Interactable nearby; // l'élément à portée, ou null

    public InteractionController(List<Entity> entities, Map<String, ItemDefinition> items,
                                 DialogueController dialogues) {
        this.entities = entities;
        this.items = items;
        this.dialogues = dialogues;
    }

    /** Appelée à chaque image. Pendant une conversation, E fait seulement défiler le texte. */
    public void update(Player player, boolean interact) {
        if (dialogues.isTalking()) {
            nearby = null;
            if (interact) {
                dialogues.advance();
            }
            return;
        }
        nearby = findNearest(player);
        if (interact && nearby != null) {
            nearby.interact(player); // polymorphisme : chaque classe du modèle sait quoi faire
            if (nearby instanceof NPC npc) {
                dialogues.talkTo(npc); // le modèle n'a pas accès à l'affichage
            }
            nearby = null;
        }
    }

    /** Texte d'aide à afficher, ou null si rien n'est à portée. */
    public String getPrompt() {
        if (nearby == null) {
            return null;
        }
        if (nearby instanceof WorldItem item) {
            return "E : Ramasser " + nameOf(item.getItemId());
        }
        return "E : " + nearby.getInteractionPrompt();
    }

    /** Nom affichable tiré de items.json, ou l'identifiant s'il est inconnu. */
    private String nameOf(String itemId) {
        ItemDefinition definition = items.get(itemId);
        return definition == null ? itemId : definition.getName();
    }

    /** Parmi tout ce qui touche la boîte agrandie d'Edward, renvoie le plus proche. */
    private Interactable findNearest(Player player) {
        Rectangle reach = new Rectangle(player.getX() - REACH, player.getY() - REACH,
                player.getWidth() + 2 * REACH, player.getHeight() + 2 * REACH);
        Interactable nearest = null;
        float nearestDistance = Float.MAX_VALUE;
        for (Entity entity : entities) {
            if (entity instanceof Interactable target && target.canInteract(player)
                    && reach.overlaps(new Rectangle(entity.getX(), entity.getY(),
                            entity.getWidth(), entity.getHeight()))) {
                float distance = distanceBetween(player, entity);
                if (distance < nearestDistance) {
                    nearest = target;
                    nearestDistance = distance;
                }
            }
        }
        return nearest;
    }

    /** Distance entre les centres de deux entités. */
    private float distanceBetween(Entity a, Entity b) {
        float dx = a.getX() + a.getWidth() / 2 - b.getX() - b.getWidth() / 2;
        float dy = a.getY() + a.getHeight() / 2 - b.getY() - b.getHeight() / 2;
        return (float) Math.hypot(dx, dy);
    }
}
