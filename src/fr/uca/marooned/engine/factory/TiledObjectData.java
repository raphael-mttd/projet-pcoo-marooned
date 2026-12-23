package fr.uca.marooned.engine.factory;

import fr.uca.marooned.engine.exception.MapLoadingException;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Représentation immuable d'un objet brut lu depuis le calque Tiled {@code Entities}.
 * <p>
 * Fournit des méthodes d'accès typées pour lire et valider les propriétés
 * personnalisées selon le contrat d'interface, en levant {@link MapLoadingException}
 * si une propriété obligatoire manque ou possède un format invalide.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public final class TiledObjectData {

    private final String id;
    private final String type;
    private final String name;
    private final float x;
    private final float y;
    private final float width;
    private final float height;
    private final Map<String, Object> properties;

    /**
     * Construit un conteneur de données pour un objet Tiled.
     *
     * @param id         identifiant unique de l'objet dans la carte
     * @param type       type (ou classe) Tiled utilisé par la fabrique d'entités
     * @param name       nom optionnel de l'objet dans Tiled
     * @param x          abscisse de l'objet
     * @param y          ordonnée de l'objet
     * @param width      largeur de l'objet
     * @param height     hauteur de l'objet
     * @param properties table des propriétés personnalisées de l'objet
     */
    public TiledObjectData(String id,
                           String type,
                           String name,
                           float x,
                           float y,
                           float width,
                           float height,
                           Map<String, Object> properties) {
        this.id = id != null ? id : "";
        this.type = type != null ? type : "";
        this.name = name != null ? name : "";
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        if (properties == null || properties.isEmpty()) {
            this.properties = Collections.emptyMap();
        } else {
            this.properties = Collections.unmodifiableMap(new LinkedHashMap<>(properties));
        }
    }

    /**
     * Retourne l'identifiant de l'objet Tiled.
     *
     * @return l'identifiant de l'objet
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le type (ou classe) Tiled de l'objet.
     *
     * @return le type de l'objet
     */
    public String getType() {
        return type;
    }

    /**
     * Retourne le nom de l'objet Tiled.
     *
     * @return le nom de l'objet
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne l'abscisse de l'objet.
     *
     * @return la coordonnée X
     */
    public float getX() {
        return x;
    }

    /**
     * Retourne l'ordonnée de l'objet.
     *
     * @return la coordonnée Y
     */
    public float getY() {
        return y;
    }

    /**
     * Retourne la largeur de l'objet.
     *
     * @return la largeur
     */
    public float getWidth() {
        return width;
    }

    /**
     * Retourne la hauteur de l'objet.
     *
     * @return la hauteur
     */
    public float getHeight() {
        return height;
    }

    /**
     * Retourne une vue non modifiable de toutes les propriétés personnalisées.
     *
     * @return les propriétés Tiled de l'objet
     */
    public Map<String, Object> getProperties() {
        return properties;
    }

    /**
     * Lit une propriété textuelle obligatoire et non vide.
     *
     * @param key nom de la propriété Tiled
     * @return la valeur textuelle correspondante
     * @throws MapLoadingException si la propriété est absente, vide ou non textuelle
     */
    public String getRequiredString(String key) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            throw missingProperty(key);
        }
        String text = String.valueOf(value);
        if (text.trim().isEmpty()) {
            throw new MapLoadingException(
                    "La propriété obligatoire '" + key + "' est vide sur l'objet " + describeObject() + ".");
        }
        return text;
    }

    /**
     * Lit une propriété textuelle optionnelle.
     *
     * @param key          nom de la propriété Tiled
     * @param defaultValue valeur retournée si la propriété est absente ou vide
     * @return la valeur lue ou {@code defaultValue}
     */
    public String getOptionalString(String key, String defaultValue) {
        Object value = properties.get(key);
        if (value == null) {
            return defaultValue;
        }
        String text = String.valueOf(value);
        return text.trim().isEmpty() ? defaultValue : text;
    }

    /**
     * Lit une propriété entière obligatoire.
     *
     * @param key nom de la propriété Tiled
     * @return la valeur entière lue
     * @throws MapLoadingException si la propriété est absente ou n'est pas un entier valide
     */
    public int getRequiredInt(String key) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            throw missingProperty(key);
        }
        return parseIntValue(key, value);
    }

    /**
     * Lit une propriété entière optionnelle.
     *
     * @param key          nom de la propriété Tiled
     * @param defaultValue valeur retournée si la propriété est absente
     * @return la valeur entière lue ou {@code defaultValue}
     * @throws MapLoadingException si la propriété présente n'est pas un entier valide
     */
    public int getOptionalInt(String key, int defaultValue) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            return defaultValue;
        }
        return parseIntValue(key, value);
    }

    /**
     * Lit une propriété flottante obligatoire.
     *
     * @param key nom de la propriété Tiled
     * @return la valeur flottante lue
     * @throws MapLoadingException si la propriété est absente ou n'est pas un nombre valide
     */
    public float getRequiredFloat(String key) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            throw missingProperty(key);
        }
        return parseFloatValue(key, value);
    }

    /**
     * Lit une propriété flottante optionnelle.
     *
     * @param key          nom de la propriété Tiled
     * @param defaultValue valeur retournée si la propriété est absente
     * @return la valeur flottante lue ou {@code defaultValue}
     * @throws MapLoadingException si la propriété présente n'est pas un nombre valide
     */
    public float getOptionalFloat(String key, float defaultValue) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            return defaultValue;
        }
        return parseFloatValue(key, value);
    }

    /**
     * Lit une propriété booléenne optionnelle.
     *
     * @param key          nom de la propriété Tiled
     * @param defaultValue valeur retournée si la propriété est absente
     * @return le booléen lu ou {@code defaultValue}
     * @throws MapLoadingException si la propriété présente n'est pas un booléen valide
     */
    public boolean getOptionalBoolean(String key, boolean defaultValue) throws MapLoadingException {
        Object value = properties.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Boolean) {
            return ((Boolean) value).booleanValue();
        }
        if (value instanceof String) {
            String normalized = ((String) value).trim().toLowerCase();
            if ("true".equals(normalized)) {
                return true;
            }
            if ("false".equals(normalized)) {
                return false;
            }
        }
        throw invalidType(key, "booléen", value);
    }

    private int parseIntValue(String key, Object value) throws MapLoadingException {
        if (value instanceof Integer || value instanceof Long || value instanceof Short || value instanceof Byte) {
            long number = ((Number) value).longValue();
            if (number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
                throw invalidType(key, "entier 32 bits", value);
            }
            return (int) number;
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt(((String) value).trim());
            } catch (NumberFormatException e) {
                throw new MapLoadingException(
                        "Propriété '" + key + "' invalide (entier attendu) sur l'objet "
                                + describeObject() + " : '" + value + "'.", e);
            }
        }
        throw invalidType(key, "entier", value);
    }

    private float parseFloatValue(String key, Object value) throws MapLoadingException {
        if (value instanceof Number) {
            float parsed = ((Number) value).floatValue();
            if (Float.isNaN(parsed) || Float.isInfinite(parsed)) {
                throw invalidType(key, "nombre réel fini", value);
            }
            return parsed;
        }
        if (value instanceof String) {
            try {
                float parsed = Float.parseFloat(((String) value).trim());
                if (Float.isNaN(parsed) || Float.isInfinite(parsed)) {
                    throw invalidType(key, "nombre réel fini", value);
                }
                return parsed;
            } catch (NumberFormatException e) {
                throw new MapLoadingException(
                        "Propriété '" + key + "' invalide (flottant attendu) sur l'objet "
                                + describeObject() + " : '" + value + "'.", e);
            }
        }
        throw invalidType(key, "flottant", value);
    }

    private MapLoadingException missingProperty(String key) {
        return new MapLoadingException(
                "Propriété obligatoire '" + key + "' manquante sur l'objet " + describeObject() + ".");
    }

    private MapLoadingException invalidType(String key, String expectedType, Object actualValue) {
        return new MapLoadingException(
                "Propriété '" + key + "' invalide (" + expectedType + " attendu) sur l'objet "
                        + describeObject() + " : '" + actualValue + "'.");
    }

    private String describeObject() {
        return "[type='" + type + "', id='" + id + "', name='" + name + "']";
    }
}
