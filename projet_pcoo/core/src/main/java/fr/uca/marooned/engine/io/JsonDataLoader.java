package fr.uca.marooned.engine.io;

import fr.uca.marooned.engine.exception.DataParsingException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Chargeur de données externes au format JSON pour le moteur du jeu.
 * <p>
 * Permet de lire et valider les fichiers de configuration des objets
 * ({@code items.json}) et des dialogues de PNJ ({@code dialogues.json})
 * tout en garantissant l'extensibilité sans recompilation grâce à des
 * structures dynamiques ({@link Map}, {@link List}).
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public class JsonDataLoader {

    private static final String KEY_ITEMS = "items";
    private static final String KEY_DIALOGUES = "dialogues";

    /**
     * Construit un nouveau chargeur de données JSON.
     */
    public JsonDataLoader() {
        // Aucun état mutable requis à l'initialisation
    }

    /**
     * Charge et analyse les définitions d'objets depuis une ressource ou un fichier JSON.
     *
     * @param filePath chemin du fichier JSON (ex. {@code "data/items.json"} ou
     *                 {@code "assets/data/items.json"})
     * @return une table non modifiable associant chaque identifiant d'objet à sa définition
     * @throws DataParsingException si le chemin est vide, la ressource introuvable,
     *                              le JSON mal formé ou un champ requis manquant
     */
    public Map<String, ItemDefinition> loadItems(String filePath) throws DataParsingException {
        validatePathString(filePath);
        return parseItems(filePath, () -> ResourceStreamHelper.openStream(filePath));
    }

    /**
     * Charge et analyse les définitions d'objets depuis un {@link Path}.
     *
     * @param path chemin NIO vers le fichier JSON des objets
     * @return une table non modifiable associant chaque identifiant d'objet à sa définition
     * @throws DataParsingException si le fichier est introuvable, le JSON mal formé
     *                              ou un champ requis manquant
     */
    public Map<String, ItemDefinition> loadItems(Path path) throws DataParsingException {
        if (path == null) {
            throw new DataParsingException("Le chemin du fichier JSON ne peut pas être null.");
        }
        return parseItems(path.toString(), () -> ResourceStreamHelper.openStream(path));
    }

    private Map<String, ItemDefinition> parseItems(String sourceLabel,
                                                   ResourceStreamHelper.StreamSupplier streamSupplier)
            throws DataParsingException {
        Map<String, Object> root = parseJsonObject(sourceLabel, streamSupplier);
        Object rawItems = root.get(KEY_ITEMS);
        if (rawItems == null) {
            throw new DataParsingException("Champ requis '" + KEY_ITEMS + "' manquant dans " + sourceLabel);
        }

        List<Object> itemEntries = requireArray(rawItems, "le champ '" + KEY_ITEMS + "'");
        Map<String, ItemDefinition> itemsById = new LinkedHashMap<>();

        for (int i = 0; i < itemEntries.size(); i++) {
            String context = "l'objet #" + i + " dans '" + KEY_ITEMS + "'";
            Map<String, Object> itemMap = requireObject(itemEntries.get(i), context);
            ItemDefinition item = parseItemDefinition(itemMap, context);
            if (itemsById.containsKey(item.getId())) {
                throw new DataParsingException("Identifiant d'objet dupliqué : '" + item.getId() + "'");
            }
            itemsById.put(item.getId(), item);
        }

        return Collections.unmodifiableMap(itemsById);
    }

    /**
     * Charge et analyse les dialogues de PNJ depuis une ressource ou un fichier JSON.
     *
     * @param filePath chemin du fichier JSON (ex. {@code "data/dialogues.json"} ou
     *                 {@code "assets/data/dialogues.json"})
     * @return une table non modifiable associant chaque {@code npcId} à ses dialogues
     * @throws DataParsingException si le chemin est vide, la ressource introuvable,
     *                              le JSON mal formé ou un champ requis manquant
     */
    public Map<String, NpcDialogue> loadDialogues(String filePath) throws DataParsingException {
        validatePathString(filePath);
        return parseDialogues(filePath, () -> ResourceStreamHelper.openStream(filePath));
    }

    /**
     * Charge et analyse les dialogues de PNJ depuis un {@link Path}.
     *
     * @param path chemin NIO vers le fichier JSON des dialogues
     * @return une table non modifiable associant chaque {@code npcId} à ses dialogues
     * @throws DataParsingException si le fichier est introuvable, le JSON mal formé
     *                              ou un champ requis manquant
     */
    public Map<String, NpcDialogue> loadDialogues(Path path) throws DataParsingException {
        if (path == null) {
            throw new DataParsingException("Le chemin du fichier JSON ne peut pas être null.");
        }
        return parseDialogues(path.toString(), () -> ResourceStreamHelper.openStream(path));
    }

    private Map<String, NpcDialogue> parseDialogues(String sourceLabel,
                                                    ResourceStreamHelper.StreamSupplier streamSupplier)
            throws DataParsingException {
        Map<String, Object> root = parseJsonObject(sourceLabel, streamSupplier);
        Object rawDialogues = root.get(KEY_DIALOGUES);
        if (rawDialogues == null) {
            throw new DataParsingException("Champ requis '" + KEY_DIALOGUES + "' manquant dans " + sourceLabel);
        }

        Map<String, Object> dialogueEntries = requireObject(rawDialogues, "le champ '" + KEY_DIALOGUES + "'");
        Map<String, NpcDialogue> dialoguesByNpc = new LinkedHashMap<>();

        for (Map.Entry<String, Object> entry : dialogueEntries.entrySet()) {
            String npcId = entry.getKey();
            if (npcId == null || npcId.trim().isEmpty()) {
                throw new DataParsingException("Identifiant de PNJ vide dans '" + KEY_DIALOGUES + "'");
            }
            String context = "le dialogue du PNJ '" + npcId + "'";
            Map<String, Object> npcMap = requireObject(entry.getValue(), context);
            NpcDialogue npcDialogue = parseNpcDialogue(npcId, npcMap, context);
            dialoguesByNpc.put(npcId, npcDialogue);
        }

        return Collections.unmodifiableMap(dialoguesByNpc);
    }

    private ItemDefinition parseItemDefinition(Map<String, Object> itemMap, String context)
            throws DataParsingException {
        String id = requireNonBlankString(itemMap, "id", context);
        String name = requireNonBlankString(itemMap, "name", context);
        String category = requireNonBlankString(itemMap, "category", context);
        String description = optionalString(itemMap, "description", "", context);
        boolean stackable = optionalBoolean(itemMap, "stackable", false, context);
        int maxStack = optionalPositiveInt(itemMap, "maxStack", 1, context);
        Map<String, Object> properties = optionalObject(itemMap, "properties", context);

        return new ItemDefinition(id, name, category, description, stackable, maxStack, properties);
    }

    private NpcDialogue parseNpcDialogue(String npcId, Map<String, Object> npcMap, String context)
            throws DataParsingException {
        String displayName = requireNonBlankString(npcMap, "displayName", context);
        String title = optionalString(npcMap, "title", "", context);

        Object rawSequences = npcMap.get("sequences");
        if (rawSequences == null) {
            throw new DataParsingException("Champ requis 'sequences' manquant pour " + context);
        }
        List<Object> sequenceEntries = requireArray(rawSequences, "le champ 'sequences' de " + context);
        List<DialogueSequence> sequences = new ArrayList<>(sequenceEntries.size());
        Map<String, Boolean> seenIds = new LinkedHashMap<>();

        for (int i = 0; i < sequenceEntries.size(); i++) {
            String seqContext = "la séquence #" + i + " de " + context;
            Map<String, Object> seqMap = requireObject(sequenceEntries.get(i), seqContext);
            DialogueSequence sequence = parseDialogueSequence(seqMap, seqContext);
            if (seenIds.containsKey(sequence.getId())) {
                throw new DataParsingException(
                        "Identifiant de séquence dupliqué '" + sequence.getId() + "' pour " + context);
            }
            seenIds.put(sequence.getId(), Boolean.TRUE);
            sequences.add(sequence);
        }

        return new NpcDialogue(npcId, displayName, title, sequences);
    }

    private DialogueSequence parseDialogueSequence(Map<String, Object> seqMap, String context)
            throws DataParsingException {
        String id = requireNonBlankString(seqMap, "id", context);

        Object rawLines = seqMap.get("lines");
        if (rawLines == null) {
            throw new DataParsingException("Champ requis 'lines' manquant pour " + context);
        }
        List<String> lines = parseStringList(rawLines, false, false, "le champ 'lines' de " + context);
        String nextSequenceId = optionalString(seqMap, "nextSequenceId", null, context);

        List<String> requiredItems = Collections.emptyList();
        Object rawRequired = seqMap.get("requiredItems");
        if (rawRequired != null) {
            requiredItems = parseStringList(
                    rawRequired, true, true, "le champ 'requiredItems' de " + context);
        }

        return new DialogueSequence(id, lines, nextSequenceId, requiredItems);
    }

    private void validatePathString(String filePath) throws DataParsingException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new DataParsingException("Le chemin du fichier JSON ne peut pas être vide.");
        }
    }

    private Map<String, Object> parseJsonObject(String sourceLabel,
                                                ResourceStreamHelper.StreamSupplier streamSupplier)
            throws DataParsingException {
        String content = readStreamContent(sourceLabel, streamSupplier);
        Object parsed = SimpleJsonParser.parse(content);
        return requireObject(parsed, "la racine du fichier " + sourceLabel);
    }

    private String readStreamContent(String sourceLabel,
                                     ResourceStreamHelper.StreamSupplier streamSupplier)
            throws DataParsingException {
        try (InputStream inputStream = streamSupplier.open();
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            StringBuilder content = new StringBuilder();
            char[] buffer = new char[4096];
            int charsRead;
            while ((charsRead = reader.read(buffer)) != -1) {
                content.append(buffer, 0, charsRead);
            }
            return content.toString();
        } catch (IOException e) {
            throw new DataParsingException("Impossible de lire le fichier JSON : " + sourceLabel, e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> requireObject(Object value, String context) throws DataParsingException {
        if (!(value instanceof Map)) {
            throw new DataParsingException("Un objet JSON était attendu pour " + context + ".");
        }
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Object> requireArray(Object value, String context) throws DataParsingException {
        if (!(value instanceof List)) {
            throw new DataParsingException("Un tableau JSON était attendu pour " + context + ".");
        }
        return (List<Object>) value;
    }

    private String requireNonBlankString(Map<String, Object> map, String key, String context)
            throws DataParsingException {
        Object value = map.get(key);
        if (value == null) {
            throw new DataParsingException("Champ requis '" + key + "' manquant pour " + context + ".");
        }
        if (!(value instanceof String)) {
            throw new DataParsingException("Le champ '" + key + "' doit être une chaîne pour " + context + ".");
        }
        String text = (String) value;
        if (text.trim().isEmpty()) {
            throw new DataParsingException("Le champ '" + key + "' ne peut pas être vide pour " + context + ".");
        }
        return text;
    }

    private String optionalString(Map<String, Object> map,
                                  String key,
                                  String defaultValue,
                                  String context) throws DataParsingException {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof String)) {
            throw new DataParsingException("Le champ '" + key + "' doit être une chaîne pour " + context + ".");
        }
        return (String) value;
    }

    private boolean optionalBoolean(Map<String, Object> map,
                                    String key,
                                    boolean defaultValue,
                                    String context) throws DataParsingException {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Boolean)) {
            throw new DataParsingException("Le champ '" + key + "' doit être un booléen pour " + context + ".");
        }
        return ((Boolean) value).booleanValue();
    }

    private int optionalPositiveInt(Map<String, Object> map,
                                    String key,
                                    int defaultValue,
                                    String context) throws DataParsingException {
        Object value = map.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (!(value instanceof Long)) {
            throw new DataParsingException("Le champ '" + key + "' doit être un entier pour " + context + ".");
        }
        long number = ((Long) value).longValue();
        if (number < 1 || number > Integer.MAX_VALUE) {
            throw new DataParsingException(
                    "Le champ '" + key + "' doit être un entier positif valide pour " + context + ".");
        }
        return (int) number;
    }

    private Map<String, Object> optionalObject(Map<String, Object> map, String key, String context)
            throws DataParsingException {
        Object value = map.get(key);
        if (value == null) {
            return Collections.emptyMap();
        }
        return requireObject(value, "le champ '" + key + "' de " + context);
    }

    private List<String> parseStringList(Object rawList,
                                         boolean allowEmpty,
                                         boolean requireNonBlankElements,
                                         String context) throws DataParsingException {
        List<Object> elements = requireArray(rawList, context);
        if (!allowEmpty && elements.isEmpty()) {
            throw new DataParsingException("La liste ne peut pas être vide pour " + context + ".");
        }
        List<String> result = new ArrayList<>(elements.size());
        for (int i = 0; i < elements.size(); i++) {
            Object element = elements.get(i);
            if (!(element instanceof String)) {
                throw new DataParsingException(
                        "Élément #" + i + " invalide (chaîne attendue) dans " + context + ".");
            }
            String text = (String) element;
            if (requireNonBlankElements && text.trim().isEmpty()) {
                throw new DataParsingException(
                        "Élément #" + i + " vide interdit dans " + context + ".");
            }
            result.add(text);
        }
        return result;
    }
}
