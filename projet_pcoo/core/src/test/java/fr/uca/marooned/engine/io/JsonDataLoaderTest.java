package fr.uca.marooned.engine.io;

import fr.uca.marooned.engine.exception.DataParsingException;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests unitaires JUnit 4 de la classe {@link JsonDataLoader}.
 * <p>
 * Couvre les cas nominaux sur les fichiers réels du projet ainsi que les cas
 * d'erreur et limites selon les principes BICEP et CORRECT (fichiers absents,
 * JSON mal formé, champs requis manquants, identifiants dupliqués).
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public class JsonDataLoaderTest {

    private static final String ITEMS_FILE_PATH = "assets/data/items.json";
    private static final String DIALOGUES_FILE_PATH = "assets/data/dialogues.json";

    /**
     * Dossier temporaire géré par JUnit 4 pour les fichiers de test isolés.
     */
    @Rule
    public final TemporaryFolder tempFolder = new TemporaryFolder();

    private JsonDataLoader loader;

    /**
     * Initialise un chargeur JSON neuf avant chaque test.
     */
    @Before
    public void setUp() {
        loader = new JsonDataLoader();
    }

    /**
     * Vérifie le chargement nominal du fichier réel {@code assets/data/items.json}
     * et la présence des objets attendus avec leurs propriétés.
     *
     * @throws DataParsingException si le chargement échoue de manière inattendue
     */
    @Test
    public void loadItems_validRealFile_loadsExpectedItemsAndProperties() throws DataParsingException {
        Map<String, ItemDefinition> items = loader.loadItems(ITEMS_FILE_PATH);

        assertEquals(6, items.size());

        ItemDefinition coconut = items.get("coconut");
        assertNotNull(coconut);
        assertEquals("coconut", coconut.getId());
        assertEquals("Noix de coco fraîche", coconut.getName());
        assertEquals("consumable", coconut.getCategory());
        assertTrue(coconut.isStackable());
        assertEquals(10, coconut.getMaxStack());
        assertEquals(25, ((Number) coconut.getProperty("healAmount")).intValue());

        ItemDefinition boneKey = items.get("bone_key");
        assertNotNull(boneKey);
        assertEquals("Clé en os", boneKey.getName());
        assertEquals("key", boneKey.getCategory());
        assertFalse(boneKey.isStackable());
        assertEquals(1, boneKey.getMaxStack());
        assertEquals("fort_gate", boneKey.getProperty("unlocks"));

        ItemDefinition cutlass = items.get("cutlass");
        assertNotNull(cutlass);
        assertEquals("Coutelas rouillé", cutlass.getName());
        assertEquals("weapon", cutlass.getCategory());
        assertFalse(cutlass.isStackable());
        assertEquals(15, ((Number) cutlass.getProperty("damageBonus")).intValue());
        assertEquals(48.0, ((Number) cutlass.getProperty("range")).doubleValue(), 0.001);

        assertTrue(items.containsKey("ship_plank"));
        assertTrue(items.containsKey("ship_sail"));
        assertTrue(items.containsKey("ship_compass"));
        assertEquals("ship_part", items.get("ship_plank").getCategory());
        assertEquals(Boolean.TRUE, items.get("ship_compass").getProperty("requiredForEscape"));
    }

    /**
     * Vérifie le chargement nominal du fichier réel {@code assets/data/dialogues.json}
     * et la structure des séquences du PNJ Barnaby.
     *
     * @throws DataParsingException si le chargement échoue de manière inattendue
     */
    @Test
    public void loadDialogues_validRealFile_loadsBarnabyAndSequences() throws DataParsingException {
        Map<String, NpcDialogue> dialogues = loader.loadDialogues(DIALOGUES_FILE_PATH);

        assertEquals(1, dialogues.size());

        NpcDialogue barnaby = dialogues.get("barnaby");
        assertNotNull(barnaby);
        assertEquals("barnaby", barnaby.getNpcId());
        assertEquals("Barnaby", barnaby.getDisplayName());
        assertEquals("Vieux quartier-maître naufragé", barnaby.getTitle());
        assertEquals(4, barnaby.getSequences().size());

        DialogueSequence intro = barnaby.getSequence("intro");
        assertNotNull(intro);
        assertEquals(3, intro.getLines().size());
        assertEquals("quest_briefing", intro.getNextSequenceId());
        assertTrue(intro.getRequiredItems().isEmpty());

        DialogueSequence complete = barnaby.getSequence("quest_complete");
        assertNotNull(complete);
        assertEquals(
                Arrays.asList("ship_plank", "ship_sail", "ship_compass"),
                complete.getRequiredItems());
        assertEquals(2, complete.getLines().size());
        assertEquals("quest_complete", complete.getNextSequenceId());
    }

    /**
     * Vérifie qu'un tableau {@code items} vide est accepté comme cas limite valide.
     *
     * @throws IOException          en cas d'erreur de création du fichier temporaire
     * @throws DataParsingException si le chargement échoue de manière inattendue
     */
    @Test
    public void loadItems_emptyItemsArray_returnsEmptyMap() throws IOException, DataParsingException {
        File file = writeTempFile("empty-items.json", "{\"items\": []}");

        Map<String, ItemDefinition> items = loader.loadItems(file.getAbsolutePath());

        assertTrue(items.isEmpty());
    }

    /**
     * Vérifie qu'un fichier d'objets inexistant lève {@link DataParsingException}
     * avec une cause d'E/S chaînée.
     */
    @Test
    public void loadItems_missingFile_throwsDataParsingExceptionWithCause() {
        String missingPath = new File(tempFolder.getRoot(), "absent-items.json").getAbsolutePath();

        DataParsingException exception = assertThrowsDataParsingException(
                () -> loader.loadItems(missingPath));

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof IOException);
    }

    /**
     * Vérifie qu'un fichier de dialogues inexistant lève {@link DataParsingException}
     * avec une cause d'E/S chaînée.
     */
    @Test
    public void loadDialogues_missingFile_throwsDataParsingExceptionWithCause() {
        String missingPath = new File(tempFolder.getRoot(), "absent-dialogues.json").getAbsolutePath();

        DataParsingException exception = assertThrowsDataParsingException(
                () -> loader.loadDialogues(missingPath));

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof IOException);
    }

    /**
     * Vérifie qu'un JSON mal formé (accolade/crochet manquant) lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadItems_malformedJsonMissingBrace_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "malformed-brace.json",
                "{\"items\": [{\"id\": \"coconut\", \"name\": \"Coco\", \"category\": \"consumable\"}");

        assertThrowsDataParsingException(() -> loader.loadItems(file.getAbsolutePath()));
    }

    /**
     * Vérifie qu'un JSON mal formé avec virgule finale invalide lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadDialogues_malformedJsonTrailingComma_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "malformed-comma.json",
                "{\"dialogues\": {\"barnaby\": {\"displayName\": \"Barnaby\", \"sequences\": [],}}}");

        assertThrowsDataParsingException(() -> loader.loadDialogues(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ racine {@code items} lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadItems_missingItemsRootField_throwsDataParsingException() throws IOException {
        File file = writeTempFile("missing-root-items.json", "{\"objects\": []}");

        assertThrowsDataParsingException(() -> loader.loadItems(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ requis {@code id} sur un objet lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadItems_missingItemIdField_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "missing-item-id.json",
                "{\"items\": [{\"name\": \"Noix de coco\", \"category\": \"consumable\"}]}");

        assertThrowsDataParsingException(() -> loader.loadItems(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ requis {@code name} sur un objet lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadItems_missingItemNameField_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "missing-item-name.json",
                "{\"items\": [{\"id\": \"coconut\", \"category\": \"consumable\"}]}");

        assertThrowsDataParsingException(() -> loader.loadItems(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ racine {@code dialogues} lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadDialogues_missingDialoguesRootField_throwsDataParsingException() throws IOException {
        File file = writeTempFile("missing-root-dialogues.json", "{\"npcs\": {}}");

        assertThrowsDataParsingException(() -> loader.loadDialogues(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ requis {@code sequences} pour un PNJ lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadDialogues_missingSequencesField_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "missing-sequences.json",
                "{\"dialogues\": {\"barnaby\": {\"displayName\": \"Barnaby\"}}}");

        assertThrowsDataParsingException(() -> loader.loadDialogues(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du champ requis {@code lines} dans une séquence lève {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadDialogues_missingLinesField_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "missing-lines.json",
                "{\"dialogues\": {\"barnaby\": {\"displayName\": \"Barnaby\", "
                        + "\"sequences\": [{\"id\": \"intro\"}]}}}");

        assertThrowsDataParsingException(() -> loader.loadDialogues(file.getAbsolutePath()));
    }

    /**
     * Vérifie que deux objets portant le même {@code id} lèvent {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadItems_duplicateItemId_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "duplicate-item-id.json",
                "{\"items\": ["
                        + "{\"id\": \"coconut\", \"name\": \"Noix 1\", \"category\": \"consumable\"},"
                        + "{\"id\": \"coconut\", \"name\": \"Noix 2\", \"category\": \"consumable\"}"
                        + "]}");

        assertThrowsDataParsingException(() -> loader.loadItems(file.getAbsolutePath()));
    }

    /**
     * Vérifie que deux séquences de dialogue d'un même PNJ portant le même {@code id}
     * lèvent {@link DataParsingException}.
     *
     * @throws IOException en cas d'erreur de création du fichier temporaire
     */
    @Test
    public void loadDialogues_duplicateSequenceId_throwsDataParsingException() throws IOException {
        File file = writeTempFile(
                "duplicate-seq-id.json",
                "{\"dialogues\": {\"barnaby\": {\"displayName\": \"Barnaby\", \"sequences\": ["
                        + "{\"id\": \"intro\", \"lines\": [\"Bonjour\"]},"
                        + "{\"id\": \"intro\", \"lines\": [\"Rebonjour\"]}"
                        + "]}}}");

        assertThrowsDataParsingException(() -> loader.loadDialogues(file.getAbsolutePath()));
    }

    /**
     * Vérifie qu'un chemin nul ou vide lève {@link DataParsingException}.
     */
    @Test
    public void loadItems_nullOrBlankPath_throwsDataParsingException() {
        assertThrowsDataParsingException(() -> loader.loadItems((String) null));
        assertThrowsDataParsingException(() -> loader.loadItems("   "));
    }

    /**
     * Vérifie le chargement prioritaire depuis le classpath du thread courant,
     * avec normalisation des séparateurs et gestion avec ou sans préfixe {@code "assets/"}.
     *
     * @throws IOException          en cas d'erreur de création de la ressource temporaire
     * @throws DataParsingException si le chargement échoue de manière inattendue
     */
    @Test
    public void loadItems_fromContextClassLoader_resolvesWithOrWithoutAssetsPrefix()
            throws IOException, DataParsingException {
        File classpathRoot = tempFolder.newFolder("cp-assets");
        File dataDir = new File(classpathRoot, "data");
        assertTrue(dataDir.mkdirs());
        File jsonFile = new File(dataDir, "cp-items.json");
        String content = "{\"items\": [{\"id\": \"rum\", \"name\": \"Rhum\", \"category\": \"consumable\"}]}";
        Files.write(jsonFile.toPath(), content.getBytes(StandardCharsets.UTF_8));

        ClassLoader previousLoader = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader customLoader = new URLClassLoader(
                new URL[] { classpathRoot.toURI().toURL() }, previousLoader)) {
            Thread.currentThread().setContextClassLoader(customLoader);

            Map<String, ItemDefinition> fromDirect = loader.loadItems("data/cp-items.json");
            Map<String, ItemDefinition> fromAssetsPrefix = loader.loadItems("assets/data/cp-items.json");
            Map<String, ItemDefinition> fromWindowsSlashes = loader.loadItems("/assets\\data\\cp-items.json");

            assertTrue(fromDirect.containsKey("rum"));
            assertTrue(fromAssetsPrefix.containsKey("rum"));
            assertTrue(fromWindowsSlashes.containsKey("rum"));
        } finally {
            Thread.currentThread().setContextClassLoader(previousLoader);
        }
    }

    private File writeTempFile(String fileName, String content) throws IOException {
        File file = tempFolder.newFile(fileName);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    private DataParsingException assertThrowsDataParsingException(ThrowingAction action) {
        try {
            action.execute();
            fail("Une DataParsingException aurait dû être levée.");
            return null;
        } catch (DataParsingException e) {
            assertNotNull(e.getMessage());
            assertFalse(e.getMessage().trim().isEmpty());
            return e;
        } catch (Exception e) {
            fail("Type d'exception inattendu : " + e.getClass().getName());
            return null;
        }
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void execute() throws Exception;
    }
}
