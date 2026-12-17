package fr.uca.marooned.engine.io;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Représentation immuable de la définition d'un objet chargée depuis un fichier
 * de configuration JSON (ex. {@code assets/data/items.json}).
 * <p>
 * Les propriétés spécifiques à chaque catégorie d'objet (soin, dégâts,
 * déverrouillage, réparation) sont stockées de manière dynamique dans une table
 * clé-valeur afin de permettre l'ajout de nouveaux types d'objets sans
 * recompilation.
 * </p>
 *
 * @author Développeur 1 (Équipe Marooned)
 * @version 1.0
 */
public final class ItemDefinition {

    private final String id;
    private final String name;
    private final String category;
    private final String description;
    private final boolean stackable;
    private final int maxStack;
    private final Map<String, Object> properties;

    /**
     * Construit une définition d'objet immuable.
     *
     * @param id          identifiant unique de l'objet (ex. {@code "coconut"})
     * @param name        nom affiché de l'objet
     * @param category    catégorie dynamique de l'objet (ex. {@code "consumable"}, {@code "key"})
     * @param description description textuelle de l'objet
     * @param stackable   indique si l'objet est empilable dans l'inventaire
     * @param maxStack    quantité maximale par emplacement d'inventaire
     * @param properties  propriétés dynamiques associées à l'objet
     */
    public ItemDefinition(String id,
                          String name,
                          String category,
                          String description,
                          boolean stackable,
                          int maxStack,
                          Map<String, Object> properties) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description != null ? description : "";
        this.stackable = stackable;
        this.maxStack = maxStack;
        if (properties == null || properties.isEmpty()) {
            this.properties = Collections.emptyMap();
        } else {
            this.properties = Collections.unmodifiableMap(new LinkedHashMap<>(properties));
        }
    }

    /**
     * Retourne l'identifiant unique de l'objet.
     *
     * @return l'identifiant de l'objet
     */
    public String getId() {
        return id;
    }

    /**
     * Retourne le nom affiché de l'objet.
     *
     * @return le nom de l'objet
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne la catégorie de l'objet sous forme de chaîne extensible.
     *
     * @return la catégorie de l'objet
     */
    public String getCategory() {
        return category;
    }

    /**
     * Retourne la description textuelle de l'objet.
     *
     * @return la description de l'objet
     */
    public String getDescription() {
        return description;
    }

    /**
     * Indique si l'objet peut être empilé dans l'inventaire.
     *
     * @return {@code true} si l'objet est empilable, {@code false} sinon
     */
    public boolean isStackable() {
        return stackable;
    }

    /**
     * Retourne la quantité maximale empilable pour cet objet.
     *
     * @return le nombre maximal d'unités par pile
     */
    public int getMaxStack() {
        return maxStack;
    }

    /**
     * Retourne une vue non modifiable des propriétés dynamiques de l'objet.
     *
     * @return la carte des propriétés personnalisées
     */
    public Map<String, Object> getProperties() {
        return properties;
    }

    /**
     * Retourne la valeur d'une propriété personnalisée si elle existe.
     *
     * @param key le nom de la propriété recherchée
     * @return la valeur associée, ou {@code null} si la propriété est absente
     */
    public Object getProperty(String key) {
        return properties.get(key);
    }
}
