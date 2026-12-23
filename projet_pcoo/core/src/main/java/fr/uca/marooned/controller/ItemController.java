package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.WorldItem;

import java.util.List;
import java.util.Map;

/** Gère le ramassage des objets posés sur la carte. */
public class ItemController {
    private static final float REACH = 12; // portée de ramassage, en pixels

    private final List<Entity> entities; // tout ce qu'il y a sur la carte
    private final Map<String, ItemDefinition> items; // le contenu de items.json
    private WorldItem nearby; // l'objet à portée, ou null

    /** Reçoit la liste et les définitions déjà chargées (injection de dépendances). */
    public ItemController(List<Entity> entities, Map<String, ItemDefinition> items) {
        this.entities = entities;
        this.items = items;
    }

    /** Appelée à chaque image : cherche un objet à portée et le ramasse si on appuie sur E. */
    public void update(Player player, boolean interact) {
        nearby = findNearbyItem(player);
        if (interact && nearby != null) {
            nearby.interact(player); // WorldItem (modèle) : ajoute à l'inventaire, marque ramassé
            nearby = null; // l'indication disparaît
        }
    }

    /** Texte d'aide à afficher, ou null si aucun objet n'est à portée. */
    public String getPrompt() {
        return nearby == null ? null : "E : Ramasser " + nameOf(nearby.getItemId());
    }

    /** Nom affichable tiré de items.json, ou l'identifiant s'il est inconnu (utilisé aussi par le Hud). */
    public String nameOf(String itemId) {
        ItemDefinition definition = items.get(itemId);
        return definition == null ? itemId : definition.getName();
    }

    /** Agrandit la boîte d'Edward de REACH et renvoie le premier objet non ramassé qui la touche. */
    private WorldItem findNearbyItem(Player player) {
        Rectangle reach = new Rectangle(player.getX() - REACH, player.getY() - REACH,
                player.getWidth() + 2 * REACH, player.getHeight() + 2 * REACH);
        for (Entity entity : entities) {
            if (entity instanceof WorldItem item && item.canInteract(player)
                    && reach.overlaps(new Rectangle(item.getX(), item.getY(), item.getWidth(), item.getHeight()))) {
                return item;
            }
        }
        return null;
    }
}
