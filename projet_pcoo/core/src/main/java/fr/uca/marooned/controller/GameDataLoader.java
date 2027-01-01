package fr.uca.marooned.controller;

import fr.uca.marooned.engine.exception.DataParsingException;
import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.io.ItemDefinition;
import fr.uca.marooned.engine.io.JsonDataLoader;
import fr.uca.marooned.engine.io.NpcDialogue;
import fr.uca.marooned.engine.io.TiledMapParser;
import fr.uca.marooned.engine.world.GameWorldData;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/** Charge les fichiers du jeu : cartes, objets et dialogues. Sans eux, on ne peut pas jouer : une erreur arrête le jeu. */
public class GameDataLoader {
    private static final String ASSETS = "assets/"; // trouvé dans le .jar comme dans le dossier du projet

    private final JsonDataLoader json = new JsonDataLoader();

    /** Une carte neuve, comme dans Tiled. Le chemin part du dossier assets, par exemple « maps/spawn.tmx ». */
    public GameWorldData loadWorld(String path) {
        try {
            return new TiledMapParser(new MaroonedEntityFactory()).parse(ASSETS + path);
        } catch (MapLoadingException e) {
            throw new IllegalStateException("Impossible de charger la carte " + path, e);
        }
    }

    /** Tous les objets, rangés par identifiant. */
    public Map<String, ItemDefinition> loadItems() {
        try {
            Map<String, ItemDefinition> items = new LinkedHashMap<>(json.loadItems(ASSETS + "data/items.json"));
            items.putAll(json.loadItems(ASSETS + "data/grotte_items.json")); // la torche de la grotte
            return items;
        } catch (DataParsingException e) {
            throw new IllegalStateException("Impossible de charger les objets", e);
        }
    }

    /** Tous les dialogues, rangés par identifiant. */
    public Map<String, NpcDialogue> loadDialogues() {
        try {
            Map<String, NpcDialogue> dialogues = new HashMap<>(json.loadDialogues(ASSETS + "data/dialogues.json"));
            dialogues.putAll(json.loadDialogues(ASSETS + "data/hints.json")); // les indices de Barnaby
            return dialogues;
        } catch (DataParsingException e) {
            throw new IllegalStateException("Impossible de charger les dialogues", e);
        }
    }
}
