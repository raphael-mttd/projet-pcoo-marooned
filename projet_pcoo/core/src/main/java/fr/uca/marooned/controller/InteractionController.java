package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.engine.io.DialogueSequence;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.Campfire;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Interactable;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.Portal;
import fr.uca.marooned.model.Sign;
import fr.uca.marooned.model.WorldItem;
import fr.uca.marooned.model.Door;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Gère la touche E : trouve ce qui est à portée d'Edward et interagit avec. */
public class InteractionController {
    private static final float REACH = 12; // portée, en pixels

    private final List<Entity> entities; // tout ce qu'il y a sur la carte
    private final Map<String, ItemDefinition> items; // le contenu de items.json
    private final DialogueController dialogues;
    private Interactable nearby; // l'élément à portée, ou null
    private Portal usedPortal; // le portail emprunté, ou null
private Door openedDoor; // la porte ouverte à cette image, ou null
    private boolean rested; // Edward s'est reposé à un feu à cette image

    public InteractionController(List<Entity> entities, Map<String, ItemDefinition> items,
                                 DialogueController dialogues) {
        this.entities = entities;
        this.items = items;
        this.dialogues = dialogues;
    }

    /** Appelée à chaque image. Pendant une conversation, E fait seulement défiler le texte. */
	public void update(Player player, boolean interact) {
	    usedPortal = null;
	    openedDoor = null;
	    rested = false;
	    if (dialogues.isTalking()) {
	        nearby = null;
	        if (interact) {
	            dialogues.advance();
	        }
	        return;
	    }
	    usedPortal = findTouchedPortal(player);
	    nearby = findNearest(player);
	    if (interact && nearby != null) {
	        if (nearby instanceof NPC npc && canTrade(npc, player)) {
	            offerTrade(npc, player); // l'échange attend la réponse du joueur
	            nearby = null;
	            return;
	        }
	        if (nearby instanceof NPC npc && canGiveHints(npc, player)) {
	            offerHints(npc, player);
	            nearby = null;
	            return;
	        }
	        nearby.interact(player); // polymorphisme : chaque classe du modèle sait quoi faire
	        if (nearby instanceof NPC npc) {
				dialogues.talkTo(npc, player); // le modèle n'a pas accès à l'affichage
	        } else if (nearby instanceof Portal portal) {
	            usedPortal = portal; // portail qui demande d'appuyer sur E
	        } else if (nearby instanceof Campfire) {
	            rested = true;
	            dialogues.say("Feu de camp", "Edward se repose et reprend des forces. S'il meurt, la partie reprendra ici.");
	        } else if (nearby instanceof Sign sign) {
	            dialogues.say("Panneau", sign.getText());
	        } else if (nearby instanceof Door door) {
	            if (door.isOpen()) {
	                openedDoor = door;
	            } else {
	                dialogues.say("Porte verrouillée", "Il faut : " + nameOf(door.getRequiredItemId()));
	            }
	        }
	        nearby = null;
	    }
	}
	
	/** Vrai si Barnaby n'a pas encore fait l'échange et qu'Edward a assez de noix de coco. */
	private boolean canTrade(NPC npc, Player player) {
	    return npc.isBarnaby() && !npc.isQuestCompleted()
	            && player.getItemQuantity(NPC.COCONUT_ITEM_ID) >= NPC.BARNABY_REQUIRED_COCONUTS;
	}

	/** Propose l'échange. Si Edward refuse, la conversation habituelle continue. */
	private void offerTrade(NPC npc, Player player) {
	    if (!dialogues.hasMet(npc)) {
	        dialogues.talkTo(npc, player); // il se présente d'abord
	        return;
	    }
	    dialogues.ask(npc.getDisplayName(),
	            "Tu as " + NPC.BARNABY_REQUIRED_COCONUTS + " noix de coco ! "
	                    + "Tu me les échanges contre ma clé en os et mon vieux coutelas ?",
	            () -> {
	                npc.interact(player); // le modèle fait l'échange
	                dialogues.say(npc.getDisplayName(), "Marché conclu ! Voici ma clé en os et mon vieux coutelas. "
	                        + "La clé ouvre la grande porte en os.");
	            },
	            () -> dialogues.talkTo(npc, player));
	}

	/** Une fois l'échange fait, Barnaby aide à trouver les pièces qui manquent. */
	private boolean canGiveHints(NPC npc, Player player) {
	    return npc.isBarnaby() && npc.isQuestCompleted() && !dialogues.hintsFor(npc, player).isEmpty();
	}

	/** Propose un indice par pièce manquante, avec les touches 1, 2 et 3. */
	private void offerHints(NPC npc, Player player) {
	    List<String> names = new ArrayList<>();
	    List<Runnable> actions = new ArrayList<>();
	    for (DialogueSequence hint : dialogues.hintsFor(npc, player)) {
	        names.add(nameOf(hint.getId()));
	        actions.add(() -> dialogues.say(npc.getDisplayName(), String.join(" ", hint.getLines())));
	    }
	    dialogues.askChoice(npc.getDisplayName(), "Tu cherches quelle pièce, moussaillon ?", names, actions);
	}

	/** Vrai si Edward vient de se reposer. GameScreen s'en sert pour enregistrer la partie. */
	public boolean hasRested() {
	    return rested;
	}

	/** Porte ouverte à cette image, ou null. GameScreen s'en sert pour libérer le passage. */
	public Door getOpenedDoor() {
	    return openedDoor;
	}

    /** Portail emprunté à cette image, ou null. GameScreen s'en sert pour changer de carte. */
    public Portal getUsedPortal() {
        return usedPortal;
    }

    /** Portail automatique (sans touche E) sur lequel marche Edward, ou null. */
    private Portal findTouchedPortal(Player player) {
        Rectangle box = new Rectangle(player.getX(), player.getY(), player.getWidth(), player.getHeight());
        for (Entity entity : entities) {
            if (entity instanceof Portal portal && isAutomatic(portal) && portal.canInteract(player)
                    && box.overlaps(new Rectangle(portal.getX(), portal.getY(),
                            portal.getWidth(), portal.getHeight()))) {
                return portal;
            }
        }
        return null;
    }

    private boolean isAutomatic(Interactable target) {
        return target instanceof Portal portal && !portal.isRequiresInteraction();
    }

    /** Texte d'aide à afficher, ou null si rien n'est à portée. */
    public String getPrompt() {
        if (nearby == null) {
            return null;
        }
        if (nearby instanceof WorldItem item) {
            return "E : Ramasser " + nameOf(item.getItemId());
        }
        if (nearby instanceof Door) {
		    return "E : Ouvrir la porte";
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
            if (entity instanceof Interactable target && !isAutomatic(target) && target.canInteract(player)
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
