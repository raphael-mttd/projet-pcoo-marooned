package fr.uca.marooned.engine.io;

import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.factory.EntityFactory;
import fr.uca.marooned.engine.world.CollisionZone;
import fr.uca.marooned.engine.world.GameWorldData;
import fr.uca.marooned.engine.world.MapMetadata;
import fr.uca.marooned.engine.world.PlayerSpawn;
import fr.uca.marooned.model.Entity;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.xml.sax.SAXException;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Tests unitaires JUnit 4 de la classe {@link TiledMapParser}.
 * <p>
 * Couvre le chargement nominal d'une carte {@code .tmx} complète (métadonnées,
 * conversion de coordonnées Y, calques {@code Ground}, {@code Collisions},
 * {@code Entities}, {@code PlayerSpawn} et enregistrement dynamique dans
 * {@link EntityFactory}) ainsi que les cas d'erreur et limites selon les
 * principes BICEP et CORRECT.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public class TiledMapParserTest {

    /**
     * Dossier temporaire géré par JUnit 4 pour les fichiers {@code .tmx} de test.
     */
    @Rule
    public final TemporaryFolder tempFolder = new TemporaryFolder();

    private EntityFactory factory;
    private TiledMapParser parser;

    /**
     * Initialise une fabrique et un parseur neufs avant chaque test.
     */
    @Before
    public void setUp() {
        factory = new EntityFactory();
        parser = new TiledMapParser(factory);
    }

    /**
     * Vérifie le chargement complet d'une carte {@code .tmx} valide contenant
     * {@code Ground}, {@code Collisions} et {@code Entities} (un {@code PlayerSpawn}
     * et une entité personnalisée enregistrée via {@code registerCreator}).
     *
     * @throws IOException         en cas d'erreur d'écriture du fichier temporaire
     * @throws MapLoadingException si le chargement échoue de manière inattendue
     */
    @Test
    public void parse_validTmxMap_loadsMetadataCollisionsSpawnAndCustomEntity()
            throws IOException, MapLoadingException {
        factory.registerCreator("Campfire", data -> new CustomTestEntity(
                data.getId(),
                data.getType(),
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight(),
                data.getRequiredString("label")));

        String tmxContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<map version=\"1.10\" orientation=\"orthogonal\" renderorder=\"right-down\" "
                + "width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">\n"
                + "  <layer id=\"1\" name=\"Ground\" width=\"10\" height=\"8\">\n"
                + "    <data encoding=\"csv\">0,0,0,0,0,0,0,0,0,0</data>\n"
                + "  </layer>\n"
                + "  <objectgroup id=\"2\" name=\"Collisions\">\n"
                + "    <object id=\"1\" name=\"cliff\" x=\"64\" y=\"32\" width=\"96\" height=\"48\"/>\n"
                + "  </objectgroup>\n"
                + "  <objectgroup id=\"3\" name=\"Entities\">\n"
                + "    <object id=\"2\" type=\"PlayerSpawn\" x=\"128\" y=\"160\" width=\"32\" height=\"32\">\n"
                + "      <properties>\n"
                + "        <property name=\"spawnId\" value=\"beach_start\"/>\n"
                + "        <property name=\"maxHp\" type=\"int\" value=\"120\"/>\n"
                + "        <property name=\"speed\" type=\"float\" value=\"180.5\"/>\n"
                + "      </properties>\n"
                + "    </object>\n"
                + "    <object id=\"3\" class=\"Campfire\" name=\"beach_fire\" x=\"192\" y=\"96\" "
                + "width=\"24\" height=\"24\">\n"
                + "      <properties>\n"
                + "        <property name=\"label\" value=\"Feu de camp\"/>\n"
                + "      </properties>\n"
                + "    </object>\n"
                + "  </objectgroup>\n"
                + "</map>\n";

        File tmxFile = writeTempFile("valid-island.tmx", tmxContent);
        GameWorldData world = parser.parse(tmxFile.getAbsolutePath());

        // Vérification des métadonnées (10x8 tuiles de 32x32 -> 320x256 px)
        MapMetadata metadata = world.getMetadata();
        assertEquals(10, metadata.getWidthInTiles());
        assertEquals(8, metadata.getHeightInTiles());
        assertEquals(32, metadata.getTileWidth());
        assertEquals(32, metadata.getTileHeight());
        assertEquals(320, metadata.getWorldWidthInPixels());
        assertEquals(256, metadata.getWorldHeightInPixels());

        // Vérification de la zone de collision et conversion Y : 256 - 32 - 48 = 176
        assertEquals(1, world.getCollisionZones().size());
        CollisionZone zone = world.getCollisionZones().get(0);
        assertEquals("cliff", zone.getName());
        assertEquals(64.0f, zone.getX(), 0.001f);
        assertEquals(176.0f, zone.getY(), 0.001f);
        assertEquals(96.0f, zone.getWidth(), 0.001f);
        assertEquals(48.0f, zone.getHeight(), 0.001f);

        // Vérification du PlayerSpawn et conversion Y : 256 - 160 - 32 = 64
        assertEquals(1, world.getPlayerSpawns().size());
        PlayerSpawn spawn = world.getPlayerSpawn("beach_start");
        assertNotNull(spawn);
        assertEquals("beach_start", spawn.getSpawnId());
        assertEquals(128.0f, spawn.getX(), 0.001f);
        assertEquals(64.0f, spawn.getY(), 0.001f);
        assertEquals(32.0f, spawn.getWidth(), 0.001f);
        assertEquals(32.0f, spawn.getHeight(), 0.001f);
        assertEquals(120, spawn.getMaxHp());
        assertEquals(180.5f, spawn.getSpeed(), 0.001f);

        // Vérification de l'entité personnalisée et conversion Y : 256 - 96 - 24 = 136
        assertEquals(1, world.getEntities().size());
        Entity entity = world.getEntities().get(0);
        assertTrue(entity instanceof CustomTestEntity);
        CustomTestEntity campfire = (CustomTestEntity) entity;
        assertEquals("3", campfire.getId());
        assertEquals("Campfire", campfire.getType());
        assertEquals(192.0f, campfire.getX(), 0.001f);
        assertEquals(136.0f, campfire.getY(), 0.001f);
        assertEquals(24.0f, campfire.getWidth(), 0.001f);
        assertEquals(24.0f, campfire.getHeight(), 0.001f);
        assertEquals("Feu de camp", campfire.getCustomLabel());
    }

    /**
     * Vérifie qu'un fichier {@code .tmx} inexistant lève {@link MapLoadingException}
     * avec la cause {@link IOException} chaînée.
     */
    @Test
    public void parse_missingFile_throwsMapLoadingExceptionWithCause() {
        String missingPath = new File(tempFolder.getRoot(), "absent-map.tmx").getAbsolutePath();

        MapLoadingException exception = assertThrowsMapLoadingException(
                () -> parser.parse(missingPath));

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof IOException);
    }

    /**
     * Vérifie qu'un document XML mal formé lève {@link MapLoadingException}
     * avec la cause {@link SAXException} chaînée.
     *
     * @throws IOException en cas d'erreur d'écriture du fichier temporaire
     */
    @Test
    public void parse_malformedXml_throwsMapLoadingExceptionWithCause() throws IOException {
        File file = writeTempFile(
                "malformed.tmx",
                "<map width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">"
                        + "<layer name=\"Ground\"></map>");

        MapLoadingException exception = assertThrowsMapLoadingException(
                () -> parser.parse(file.getAbsolutePath()));

        assertNotNull(exception.getCause());
        assertTrue(exception.getCause() instanceof SAXException);
    }

    /**
     * Vérifie que l'absence du calque {@code Ground} lève {@link MapLoadingException}.
     *
     * @throws IOException en cas d'erreur d'écriture du fichier temporaire
     */
    @Test
    public void parse_missingGroundLayer_throwsMapLoadingException() throws IOException {
        File file = writeTempFile(
                "missing-ground.tmx",
                "<map width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">\n"
                        + "  <objectgroup name=\"Collisions\"/>\n"
                        + "  <objectgroup name=\"Entities\"/>\n"
                        + "</map>");

        assertThrowsMapLoadingException(() -> parser.parse(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du calque {@code Collisions} lève {@link MapLoadingException}.
     *
     * @throws IOException en cas d'erreur d'écriture du fichier temporaire
     */
    @Test
    public void parse_missingCollisionsLayer_throwsMapLoadingException() throws IOException {
        File file = writeTempFile(
                "missing-collisions.tmx",
                "<map width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">\n"
                        + "  <layer name=\"Ground\" width=\"10\" height=\"8\"/>\n"
                        + "  <objectgroup name=\"Entities\"/>\n"
                        + "</map>");

        assertThrowsMapLoadingException(() -> parser.parse(file.getAbsolutePath()));
    }

    /**
     * Vérifie que l'absence du calque {@code Entities} lève {@link MapLoadingException}.
     *
     * @throws IOException en cas d'erreur d'écriture du fichier temporaire
     */
    @Test
    public void parse_missingEntitiesLayer_throwsMapLoadingException() throws IOException {
        File file = writeTempFile(
                "missing-entities.tmx",
                "<map width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">\n"
                        + "  <layer name=\"Ground\" width=\"10\" height=\"8\"/>\n"
                        + "  <objectgroup name=\"Collisions\"/>\n"
                        + "</map>");

        assertThrowsMapLoadingException(() -> parser.parse(file.getAbsolutePath()));
    }

    /**
     * Vérifie qu'un objet possédant un type Tiled inconnu dans {@code Entities}
     * lève {@link MapLoadingException}.
     *
     * @throws IOException en cas d'erreur d'écriture du fichier temporaire
     */
    @Test
    public void parse_unknownEntityType_throwsMapLoadingException() throws IOException {
        File file = writeTempFile(
                "unknown-entity.tmx",
                "<map width=\"10\" height=\"8\" tilewidth=\"32\" tileheight=\"32\">\n"
                        + "  <layer name=\"Ground\" width=\"10\" height=\"8\"/>\n"
                        + "  <objectgroup name=\"Collisions\"/>\n"
                        + "  <objectgroup name=\"Entities\">\n"
                        + "    <object id=\"9\" type=\"UnknownCreature\" x=\"10\" y=\"20\" "
                        + "width=\"16\" height=\"16\"/>\n"
                        + "  </objectgroup>\n"
                        + "</map>");

        assertThrowsMapLoadingException(() -> parser.parse(file.getAbsolutePath()));
    }

    /**
     * Vérifie qu'un chemin nul ou vide lève {@link MapLoadingException}.
     */
    @Test
    public void parse_nullOrBlankPath_throwsMapLoadingException() {
        assertThrowsMapLoadingException(() -> parser.parse((String) null));
        assertThrowsMapLoadingException(() -> parser.parse("   "));
    }

    /**
     * Vérifie le chargement d'une carte {@code .tmx} depuis le classpath du thread courant
     * avec ou sans préfixe {@code "assets/"} et normalisation des séparateurs.
     *
     * @throws IOException         en cas d'erreur de création du fichier temporaire
     * @throws MapLoadingException si le chargement échoue de manière inattendue
     */
    @Test
    public void parse_fromContextClassLoader_resolvesWithOrWithoutAssetsPrefix()
            throws IOException, MapLoadingException {
        File classpathRoot = tempFolder.newFolder("cp-tmx-root");
        File mapsDir = new File(classpathRoot, "maps");
        assertTrue(mapsDir.mkdirs());
        File tmxFile = new File(mapsDir, "island.tmx");
        String tmxContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<map width=\"4\" height=\"3\" tilewidth=\"16\" tileheight=\"16\">\n"
                + "  <layer id=\"1\" name=\"Ground\" width=\"4\" height=\"3\"/>\n"
                + "  <objectgroup id=\"2\" name=\"Collisions\"/>\n"
                + "  <objectgroup id=\"3\" name=\"Entities\"/>\n"
                + "</map>\n";
        Files.write(tmxFile.toPath(), tmxContent.getBytes(StandardCharsets.UTF_8));

        ClassLoader previousLoader = Thread.currentThread().getContextClassLoader();
        try (URLClassLoader customLoader = new URLClassLoader(
                new URL[] { classpathRoot.toURI().toURL() }, previousLoader)) {
            Thread.currentThread().setContextClassLoader(customLoader);

            GameWorldData direct = parser.parse("maps/island.tmx");
            GameWorldData withAssets = parser.parse("assets/maps/island.tmx");
            GameWorldData withBackslashes = parser.parse("/assets\\maps\\island.tmx");

            assertEquals(4, direct.getMetadata().getWidthInTiles());
            assertEquals(3, withAssets.getMetadata().getHeightInTiles());
            assertEquals(64, withBackslashes.getMetadata().getWorldWidthInPixels());
        } finally {
            Thread.currentThread().setContextClassLoader(previousLoader);
        }
    }

    private File writeTempFile(String fileName, String content) throws IOException {
        File file = tempFolder.newFile(fileName);
        Files.write(file.toPath(), content.getBytes(StandardCharsets.UTF_8));
        return file;
    }

    private MapLoadingException assertThrowsMapLoadingException(ThrowingAction action) {
        try {
            action.execute();
            fail("Une MapLoadingException aurait dû être levée.");
            return null;
        } catch (MapLoadingException e) {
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

    /**
     * Sous-classe minimale de test héritant de {@link Entity} afin de valider
     * l'enregistrement dynamique dans {@link EntityFactory} sans dépendre des
     * implémentations concrètes du package {@code model}.
     */
    private static final class CustomTestEntity extends Entity {

        private final String customLabel;

        private CustomTestEntity(String id,
                                 String type,
                                 float x,
                                 float y,
                                 float width,
                                 float height,
                                 String customLabel) {
            super(id, type, x, y, width, height);
            this.customLabel = customLabel;
        }

        @Override
        public void update(float delta) {
            // Aucun comportement métier requis pour le test du parseur
        }

        private String getCustomLabel() {
            return customLabel;
        }
    }
}
