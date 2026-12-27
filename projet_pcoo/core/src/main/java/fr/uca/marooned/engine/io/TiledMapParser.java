package fr.uca.marooned.engine.io;

import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.factory.EntityFactory;
import fr.uca.marooned.engine.factory.TiledObjectData;
import fr.uca.marooned.engine.world.CollisionZone;
import fr.uca.marooned.engine.world.GameWorldData;
import fr.uca.marooned.engine.world.MapMetadata;
import fr.uca.marooned.engine.world.PlayerSpawn;
import fr.uca.marooned.model.Entity;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyseur de cartes Tiled au format XML ({@code .tmx}) reposant uniquement sur
 * le JDK standard.
 * <p>
 * Lit les métadonnées de la carte, valide la présence des calques obligatoires
 * ({@code Ground}, {@code Collisions}, {@code Entities}), convertit les
 * coordonnées Y du repère Tiled (haut vers bas) vers le repère LibGDX (bas
 * vers haut), puis délègue l'instanciation des entités à {@link EntityFactory}
 * afin de produire un conteneur pur {@link GameWorldData}.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public class TiledMapParser {

    private static final String LAYER_GROUND = "Ground";
    private static final String LAYER_COLLISIONS = "Collisions";
    private static final String LAYER_ENTITIES = "Entities";
    private static final String TYPE_PLAYER_SPAWN = "PlayerSpawn";

    private static final Map<String, PropertyConverter> PROPERTY_CONVERTERS = createPropertyConverters();

    private final EntityFactory entityFactory;

    /**
     * Construit un parseur de cartes Tiled utilisant une instance par défaut
     * de {@link EntityFactory}.
     */
    public TiledMapParser() {
        this(new EntityFactory());
    }

    /**
     * Construit un parseur de cartes Tiled s'appuyant sur une fabrique d'entités
     * fournie par l'appelant.
     *
     * @param entityFactory fabrique extensible utilisée pour instancier les entités
     */
    public TiledMapParser(EntityFactory entityFactory) {
        if (entityFactory == null) {
            throw new IllegalArgumentException("La fabrique EntityFactory ne peut pas être null.");
        }
        this.entityFactory = entityFactory;
    }

    /**
     * Retourne la fabrique d'entités associée à ce parseur.
     *
     * @return l'instance de {@link EntityFactory}
     */
    public EntityFactory getEntityFactory() {
        return entityFactory;
    }

    /**
     * Charge et analyse une carte Tiled ({@code .tmx}) à partir de son chemin
     * (ressource du classpath ou fichier local).
     *
     * @param filePath chemin du fichier {@code .tmx} à charger
     * @return le conteneur {@link GameWorldData} complet de la carte
     * @throws MapLoadingException si le chemin est vide, la ressource introuvable,
     *                             le XML mal formé ou si le contrat Tiled n'est pas respecté
     */
    public GameWorldData parse(String filePath) throws MapLoadingException {
        if (filePath == null || filePath.trim().isEmpty()) {
            throw new MapLoadingException("Le chemin de la carte Tiled ne peut pas être vide.");
        }
        return parseFromSource(filePath, () -> ResourceStreamHelper.openStream(filePath));
    }

    /**
     * Charge et analyse une carte Tiled ({@code .tmx}) à partir d'un {@link Path}.
     *
     * @param path chemin NIO du fichier {@code .tmx} à charger
     * @return le conteneur {@link GameWorldData} complet de la carte
     * @throws MapLoadingException si le fichier est introuvable, le XML mal formé
     *                             ou si un calque/propriété obligatoire manque
     */
    public GameWorldData parse(Path path) throws MapLoadingException {
        if (path == null) {
            throw new MapLoadingException("Le chemin de la carte Tiled ne peut pas être null.");
        }
        return parseFromSource(path.toString(), () -> ResourceStreamHelper.openStream(path));
    }

    private GameWorldData parseFromSource(String sourceLabel,
                                          ResourceStreamHelper.StreamSupplier streamSupplier)
            throws MapLoadingException {
        Document document = parseXmlDocument(sourceLabel, streamSupplier);
        Element mapElement = document.getDocumentElement();
        if (mapElement == null || !"map".equals(mapElement.getTagName())) {
            throw new MapLoadingException(
                    "Élément racine '<map>' attendu dans la carte Tiled : " + sourceLabel);
        }

        MapMetadata metadata = extractMetadata(mapElement);
        float worldHeight = metadata.getWorldHeightInPixels();

        Map<String, Element> tileLayers = collectDirectElementsByName(mapElement, "layer");
        Map<String, Element> objectGroups = collectDirectElementsByName(mapElement, "objectgroup");

        if (!tileLayers.containsKey(LAYER_GROUND)) {
            throw new MapLoadingException(
                    "Calque de tuiles obligatoire '" + LAYER_GROUND + "' manquant dans " + sourceLabel + ".");
        }
        Element collisionsLayer = objectGroups.get(LAYER_COLLISIONS);
        if (collisionsLayer == null) {
            throw new MapLoadingException(
                    "Calque d'objets obligatoire '" + LAYER_COLLISIONS + "' manquant dans " + sourceLabel + ".");
        }
        Element entitiesLayer = objectGroups.get(LAYER_ENTITIES);
        if (entitiesLayer == null) {
            throw new MapLoadingException(
                    "Calque d'objets obligatoire '" + LAYER_ENTITIES + "' manquant dans " + sourceLabel + ".");
        }

        List<CollisionZone> collisionZones = extractCollisionZones(collisionsLayer, worldHeight);
        List<PlayerSpawn> playerSpawns = new ArrayList<>();
        List<Entity> entities = new ArrayList<>();
        extractEntitiesAndSpawns(entitiesLayer, worldHeight, playerSpawns, entities);

        return new GameWorldData(metadata, playerSpawns, entities, collisionZones);
    }

    private static Map<String, PropertyConverter> createPropertyConverters() {
        Map<String, PropertyConverter> converters = new LinkedHashMap<>();
        converters.put("string", raw -> raw);
        converters.put("int", raw -> {
            try {
                return Integer.valueOf(raw.trim());
            } catch (NumberFormatException e) {
                throw new MapLoadingException("Valeur entière Tiled invalide : '" + raw + "'.", e);
            }
        });
        converters.put("float", raw -> {
            try {
                float value = Float.parseFloat(raw.trim());
                if (Float.isNaN(value) || Float.isInfinite(value)) {
                    throw new MapLoadingException("Valeur flottante Tiled invalide : '" + raw + "'.");
                }
                return Float.valueOf(value);
            } catch (NumberFormatException e) {
                throw new MapLoadingException("Valeur flottante Tiled invalide : '" + raw + "'.", e);
            }
        });
        converters.put("bool", raw -> {
            String normalized = raw.trim().toLowerCase();
            if ("true".equals(normalized)) {
                return Boolean.TRUE;
            }
            if ("false".equals(normalized)) {
                return Boolean.FALSE;
            }
            throw new MapLoadingException("Valeur booléenne Tiled invalide : '" + raw + "'.");
        });
        return Collections.unmodifiableMap(converters);
    }

    private Document parseXmlDocument(String sourceLabel,
                                      ResourceStreamHelper.StreamSupplier streamSupplier)
            throws MapLoadingException {
        try (InputStream inputStream = streamSupplier.open()) {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            DocumentBuilder builder = factory.newDocumentBuilder();
            return builder.parse(inputStream);
        } catch (IOException | SAXException | ParserConfigurationException e) {
            throw new MapLoadingException(
                    "Impossible de charger ou analyser la carte Tiled : " + sourceLabel, e);
        }
    }

    private MapMetadata extractMetadata(Element mapElement) throws MapLoadingException {
        int width = parseRequiredPositiveIntAttr(mapElement, "width", "<map>");
        int height = parseRequiredPositiveIntAttr(mapElement, "height", "<map>");
        int tileWidth = parseRequiredPositiveIntAttr(mapElement, "tilewidth", "<map>");
        int tileHeight = parseRequiredPositiveIntAttr(mapElement, "tileheight", "<map>");
        return new MapMetadata(width, height, tileWidth, tileHeight);
    }

    private Map<String, Element> collectDirectElementsByName(Element parent, String tagName) {
        Map<String, Element> result = new LinkedHashMap<>();
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                if (tagName.equals(element.getTagName())) {
                    String name = element.getAttribute("name");
                    if (!name.trim().isEmpty()) {
                        result.put(name, element);
                    }
                }
            }
        }
        return result;
    }

    private List<CollisionZone> extractCollisionZones(Element collisionsLayer, float worldHeight)
            throws MapLoadingException {
        List<Element> objectElements = collectDirectChildElements(collisionsLayer, "object");
        List<CollisionZone> zones = new ArrayList<>(objectElements.size());

        for (Element objectElement : objectElements) {
            String name = objectElement.getAttribute("name");
            String context = "l'objet de collision '" + name + "'";
            float x = parseRequiredFloatAttr(objectElement, "x", context);
            float tiledY = parseRequiredFloatAttr(objectElement, "y", context);
            float width = parseOptionalNonNegativeFloatAttr(objectElement, "width", 0.0f, context);
            float height = parseOptionalNonNegativeFloatAttr(objectElement, "height", 0.0f, context);
            float convertedY = convertTiledY(tiledY, height, worldHeight);
            zones.add(new CollisionZone(name, x, convertedY, width, height));
        }
        return zones;
    }

    private void extractEntitiesAndSpawns(Element entitiesLayer,
                                          float worldHeight,
                                          List<PlayerSpawn> playerSpawns,
                                          List<Entity> entities) throws MapLoadingException {
        List<Element> objectElements = collectDirectChildElements(entitiesLayer, "object");
        for (Element objectElement : objectElements) {
            TiledObjectData objectData = toTiledObjectData(objectElement, worldHeight);
            if (TYPE_PLAYER_SPAWN.equals(objectData.getType())) {
                playerSpawns.add(entityFactory.createPlayerSpawn(objectData));
            } else {
                entities.add(entityFactory.createEntity(objectData));
            }
        }
    }

    private TiledObjectData toTiledObjectData(Element objectElement, float worldHeight)
            throws MapLoadingException {
        String id = objectElement.getAttribute("id");
        String name = objectElement.getAttribute("name");
        String type = resolveObjectType(objectElement);
        String context = "l'objet Tiled [id='" + id + "', name='" + name + "', type='" + type + "']";

        float x = parseRequiredFloatAttr(objectElement, "x", context);
        float tiledY = parseRequiredFloatAttr(objectElement, "y", context);
        float width = parseOptionalNonNegativeFloatAttr(objectElement, "width", 0.0f, context);
        float height = parseOptionalNonNegativeFloatAttr(objectElement, "height", 0.0f, context);
        float convertedY = convertTiledY(tiledY, height, worldHeight);

        Map<String, Object> properties = extractProperties(objectElement, context);
        return new TiledObjectData(id, type, name, x, convertedY, width, height, properties);
    }

    private String resolveObjectType(Element objectElement) {
        String type = objectElement.getAttribute("type");
        if (type != null && !type.trim().isEmpty()) {
            return type.trim();
        }
        String clazz = objectElement.getAttribute("class");
        return clazz != null ? clazz.trim() : "";
    }

    private Map<String, Object> extractProperties(Element objectElement, String context)
            throws MapLoadingException {
        List<Element> propertiesContainers = collectDirectChildElements(objectElement, "properties");
        if (propertiesContainers.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<String, Object> properties = new LinkedHashMap<>();
        for (Element container : propertiesContainers) {
            List<Element> propertyElements = collectDirectChildElements(container, "property");
            for (Element propElement : propertyElements) {
                String propName = propElement.getAttribute("name");
                if (propName.trim().isEmpty()) {
                    throw new MapLoadingException(
                            "Propriété Tiled sans nom détectée sur " + context + ".");
                }
                String propType = propElement.getAttribute("type");
                String rawValue = propElement.hasAttribute("value")
                        ? propElement.getAttribute("value")
                        : propElement.getTextContent();
                Object convertedValue = convertPropertyValue(propType, rawValue, propName, context);
                properties.put(propName, convertedValue);
            }
        }
        return properties;
    }

    private Object convertPropertyValue(String propType,
                                        String rawValue,
                                        String propName,
                                        String context) throws MapLoadingException {
        if (propType == null || propType.trim().isEmpty()) {
            return rawValue;
        }
        PropertyConverter converter = PROPERTY_CONVERTERS.get(propType.trim().toLowerCase());
        if (converter == null) {
            return rawValue;
        }
        try {
            return converter.convert(rawValue);
        } catch (MapLoadingException e) {
            throw new MapLoadingException(
                    "Erreur sur la propriété '" + propName + "' de " + context + " : " + e.getMessage(),
                    e);
        }
    }

    private List<Element> collectDirectChildElements(Element parent, String tagName) {
        List<Element> elements = new ArrayList<>();
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node node = children.item(i);
            if (node.getNodeType() == Node.ELEMENT_NODE) {
                Element element = (Element) node;
                if (tagName.equals(element.getTagName())) {
                    elements.add(element);
                }
            }
        }
        return elements;
    }

    private int parseRequiredPositiveIntAttr(Element element, String attrName, String context)
            throws MapLoadingException {
        if (!element.hasAttribute(attrName)) {
            throw new MapLoadingException(
                    "Attribut obligatoire '" + attrName + "' manquant sur " + context + ".");
        }
        String raw = element.getAttribute(attrName);
        try {
            int value = Integer.parseInt(raw.trim());
            if (value <= 0) {
                throw new MapLoadingException(
                        "L'attribut '" + attrName + "' doit être strictement positif sur "
                                + context + " (valeur : " + value + ").");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new MapLoadingException(
                    "Attribut entier invalide '" + attrName + "' sur " + context + " : '" + raw + "'.",
                    e);
        }
    }

    private float parseRequiredFloatAttr(Element element, String attrName, String context)
            throws MapLoadingException {
        if (!element.hasAttribute(attrName)) {
            throw new MapLoadingException(
                    "Attribut obligatoire '" + attrName + "' manquant sur " + context + ".");
        }
        return parseFiniteFloat(element.getAttribute(attrName), attrName, context);
    }

    private float parseOptionalNonNegativeFloatAttr(Element element,
                                                    String attrName,
                                                    float defaultValue,
                                                    String context) throws MapLoadingException {
        if (!element.hasAttribute(attrName)) {
            return defaultValue;
        }
        float value = parseFiniteFloat(element.getAttribute(attrName), attrName, context);
        if (value < 0.0f) {
            throw new MapLoadingException(
                    "L'attribut '" + attrName + "' doit être positif ou nul sur "
                            + context + " (valeur : " + value + ").");
        }
        return value;
    }

    private float parseFiniteFloat(String raw, String attrName, String context)
            throws MapLoadingException {
        try {
            float value = Float.parseFloat(raw.trim());
            if (Float.isNaN(value) || Float.isInfinite(value)) {
                throw new MapLoadingException(
                        "Attribut flottant invalide '" + attrName + "' sur " + context + " : '" + raw + "'.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new MapLoadingException(
                    "Attribut flottant invalide '" + attrName + "' sur " + context + " : '" + raw + "'.",
                    e);
        }
    }

    /**
     * Convertit une ordonnée Tiled (origine en haut à gauche) vers le repère
     * LibGDX (origine en bas à gauche).
     *
     * @param tiledY      ordonnée supérieure dans Tiled
     * @param height      hauteur de l'objet
     * @param worldHeight hauteur totale de la carte en pixels
     * @return l'ordonnée inférieure correspondante dans le repère LibGDX
     */
    private float convertTiledY(float tiledY, float height, float worldHeight) {
        return worldHeight - tiledY - height;
    }

    @FunctionalInterface
    private interface PropertyConverter {
        Object convert(String rawValue) throws MapLoadingException;
    }
}
