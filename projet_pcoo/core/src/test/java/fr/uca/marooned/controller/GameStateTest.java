package fr.uca.marooned.controller;

import fr.uca.marooned.model.Player;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class GameStateTest {

    @Test
    public void laterChangesDoNotModifyTheSavedGame() {
        Player player = new Player("edward", 0, 0, 15, 24, 100, 150);
        player.addItem("coconut", 1);
        Map<String, WorldState> worlds = new HashMap<>();
        GameState state = new GameState("maps/a.tmx", 5, 6, player.getInventorySnapshot(), worlds,
                new DialogueController.State(Map.of(), false), 0);

        player.addItem("coconut", 1); // la partie continue après le feu de camp
        player.addItem("cutlass", 1);
        worlds.put("maps/b.tmx", null);
        assertEquals(Map.of("coconut", 1), state.inventory());
        assertEquals(0, state.worlds().size());
    }
}
