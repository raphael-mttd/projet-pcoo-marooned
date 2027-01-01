package fr.uca.marooned.controller;

import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.Interactable;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.model.WorldItem;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Photo d'une carte : ce que le joueur y a déjà changé. S'applique à la même carte, rechargée depuis Tiled. */
public class WorldState {
    private final Set<String> used = new HashSet<>(); // objets ramassés, portes et grilles ouvertes, quêtes terminées
    private final Map<String, Integer> monsterHp = new HashMap<>(); // vie de chaque monstre, 0 s'il est vaincu

    /** Prend la photo d'une carte. */
    public WorldState(List<Entity> entities) {
        for (Entity entity : entities) {
            if (isUsed(entity)) {
                used.add(entity.getId());
            } else if (entity instanceof Monster monster) {
                monsterHp.put(monster.getId(), monster.getHp());
            }
        }
    }

    /** Remet une carte neuve dans l'état de la photo. Les monstres vivants repartent de leur point de départ. */
    public void applyTo(List<Entity> entities) {
        for (Entity entity : entities) {
            if (used.contains(entity.getId())) {
                use(entity);
            } else if (entity instanceof Monster monster && monsterHp.containsKey(monster.getId())) {
                monster.takeDamage(monster.getMaxHp() - monsterHp.get(monster.getId()));
            }
        }
    }

    private boolean isUsed(Entity entity) {
        return entity instanceof WorldItem item && item.isCollected()
                || entity instanceof Door door && door.isOpen()
                || entity instanceof PuzzleGate gate && gate.isOpen()
                || entity instanceof NPC npc && npc.isQuestCompleted();
    }

    /** Refait l'interaction avec un joueur fictif, qui a l'objet demandé : Edward ne gagne et ne perd rien. */
    private void use(Entity entity) {
        Player standIn = new Player("stand-in", 0, 0, 1, 1, 1, 0);
        if (entity instanceof GuardedItem item) {
            item.reveal(); // sinon on ne pourrait pas le ramasser
        }
        if (entity instanceof Door door && !door.getRequiredItemId().isBlank()) {
            standIn.addItem(door.getRequiredItemId(), 1);
        } else if (entity instanceof NPC) {
            standIn.addItem(NPC.COCONUT_ITEM_ID, NPC.BARNABY_REQUIRED_COCONUTS);
        }
        if (entity instanceof PuzzleGate gate) {
            gate.open();
        } else if (entity instanceof Interactable target) {
            target.interact(standIn);
        }
    }
}
