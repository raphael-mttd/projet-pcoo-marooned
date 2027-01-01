package fr.uca.marooned.controller;

import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.engine.world.GameWorldData;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Guarded;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.Portal;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/** Vérifie les vrais fichiers du jeu. */
public class GameDataLoaderTest {
    private final GameDataLoader loader = new GameDataLoader();

    @Test
    public void everyMapCanBeReachedAndEveryPortalArrivesSomewhere() {
        Map<String, GameWorldData> worlds = loadAllWorlds();
        assertEquals(Set.of("maps/spawn.tmx", "maps/map_planche.tmx", "maps/map_voile.tmx", "maps/grotte.tmx"),
                worlds.keySet());
        for (GameWorldData world : worlds.values()) {
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Portal portal) {
                    assertNotNull(portal.getTargetMap() + " : " + portal.getTargetSpawnId(),
                            worlds.get(portal.getTargetMap()).getPlayerSpawn(portal.getTargetSpawnId()));
                }
            }
        }
    }

    @Test
    public void everyGuardIsAMonsterOfTheSameMap() {
        for (GameWorldData world : loadAllWorlds().values()) {
            Set<String> monsters = world.getEntities().stream().filter(Monster.class::isInstance)
                    .map(Entity::getId).collect(Collectors.toSet());
            for (Entity entity : world.getEntities()) {
                if (entity instanceof Guarded guarded) {
                    assertTrue(monsters.containsAll(guarded.getGuardIds()));
                }
            }
        }
    }

    @Test
    public void itemsAndDialoguesComeFromAllTheirFiles() {
        assertTrue(loader.loadItems().keySet().containsAll(Set.of("coconut", "cutlass", "torch")));
        assertTrue(loader.loadDialogues().size() > 1); // ceux de Barnaby, et ses indices
    }

    @Test
    public void itemEffectsComeFromTheItemsFile() {
        Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
        player.addItem("coconut", 1);
        player.addItem("cutlass", 1);
        player.takeDamage(80);
        loader.applyItemEffects(Map.of(
                "coconut", item("coconut", Map.of("healAmount", 50)),
                "cutlass", item("cutlass", Map.of("damageBonus", 30, "range", 60.5))), player);
        player.useItem("coconut");
        assertEquals(70, player.getHp());
        assertEquals(40, player.getAttackDamage()); // 10 à mains nues, plus le coutelas
        assertEquals(60.5f, player.getAttackRange(), 0);
    }

    @Test
    public void missingItemEffectsKeepTheDefaultValues() {
        Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
        player.addItem("cutlass", 1);
        loader.applyItemEffects(Map.of("cutlass", item("cutlass", Map.of())), player);
        assertEquals(25, player.getAttackDamage());
        assertEquals(48, player.getAttackRange(), 0);
    }

    private static ItemDefinition item(String id, Map<String, Object> properties) {
        return new ItemDefinition(id, id, "test", "", false, 1, properties);
    }

    @Test
    public void missingMapStopsTheGameWithAClearMessage() {
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> loader.loadWorld("maps/absente.tmx"));
        assertTrue(error.getMessage().contains("maps/absente.tmx"));
    }

    /** Toutes les cartes, en suivant les portails depuis la carte de départ. */
    private Map<String, GameWorldData> loadAllWorlds() {
        Map<String, GameWorldData> worlds = new HashMap<>();
        Deque<String> toVisit = new ArrayDeque<>(Set.of("maps/spawn.tmx"));
        while (!toVisit.isEmpty()) {
            String path = toVisit.pop();
            if (!worlds.containsKey(path)) {
                worlds.put(path, loader.loadWorld(path));
                for (Entity entity : worlds.get(path).getEntities()) {
                    if (entity instanceof Portal portal) {
                        toVisit.add(portal.getTargetMap());
                    }
                }
            }
        }
        return worlds;
    }
}
