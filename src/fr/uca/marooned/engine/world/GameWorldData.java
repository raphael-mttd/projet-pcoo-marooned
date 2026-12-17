package fr.uca.marooned.engine.world;

import fr.uca.marooned.model.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Conteneur de données pur produit par le moteur lors du chargement d'une carte Tiled.
 * <p>
 * Encapsule sans aucune dépendance graphique LibGDX :
 * <ul>
 *     <li>les métadonnées dimensionnelles de la carte ({@link MapMetadata}),</li>
 *     <li>les points d'apparition du joueur ({@link PlayerSpawn}),</li>
 *     <li>la liste des entités du modèle instanciées ({@link Entity}),</li>
 *     <li>les zones de collision extraites du calque {@code Collisions} ({@link CollisionZone}).</li>
 * </ul>
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public final class GameWorldData {

    private final MapMetadata metadata;
    private final List<PlayerSpawn> playerSpawns;
    private final Map<String, PlayerSpawn> spawnsById;
    private final List<Entity> entities;
    private final List<CollisionZone> collisionZones;

    /**
     * Construit un conteneur {@code GameWorldData} immuable dans sa structure.
     *
     * @param metadata       métadonnées dimensionnelles de la carte
     * @param playerSpawns   liste des points d'apparition du joueur
     * @param entities       liste des entités instanciées depuis le calque {@code Entities}
     * @param collisionZones liste des zones bloquantes extraites du calque {@code Collisions}
     */
    public GameWorldData(MapMetadata metadata,
                         List<PlayerSpawn> playerSpawns,
                         List<Entity> entities,
                         List<CollisionZone> collisionZones) {
        if (metadata == null) {
            throw new IllegalArgumentException("Les métadonnées de la carte ne peuvent pas être null.");
        }
        this.metadata = metadata;

        if (playerSpawns == null || playerSpawns.isEmpty()) {
            this.playerSpawns = Collections.emptyList();
            this.spawnsById = Collections.emptyMap();
        } else {
            this.playerSpawns = Collections.unmodifiableList(new ArrayList<>(playerSpawns));
            Map<String, PlayerSpawn> index = new LinkedHashMap<>();
            for (PlayerSpawn spawn : playerSpawns) {
                if (spawn != null) {
                    index.put(spawn.getSpawnId(), spawn);
                }
            }
            this.spawnsById = Collections.unmodifiableMap(index);
        }

        this.entities = entities == null || entities.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(entities));

        this.collisionZones = collisionZones == null || collisionZones.isEmpty()
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(collisionZones));
    }

    /**
     * Retourne les métadonnées dimensionnelles de la carte.
     *
     * @return les métadonnées de la carte
     */
    public MapMetadata getMetadata() {
        return metadata;
    }

    /**
     * Retourne la liste non modifiable de tous les points d'apparition du joueur.
     *
     * @return les points d'apparition chargés
     */
    public List<PlayerSpawn> getPlayerSpawns() {
        return playerSpawns;
    }

    /**
     * Recherche un point d'apparition par son identifiant {@code spawnId}.
     *
     * @param spawnId l'identifiant du point d'apparition recherché
     * @return le {@link PlayerSpawn} correspondant, ou {@code null} s'il n'existe pas
     */
    public PlayerSpawn getPlayerSpawn(String spawnId) {
        if (spawnId == null) {
            return null;
        }
        return spawnsById.get(spawnId);
    }

    /**
     * Retourne le point d'apparition par défaut (identifiant {@code "default"},
     * ou le premier point disponible si aucun ne porte l'identifiant {@code "default"}).
     *
     * @return le point d'apparition par défaut, ou {@code null} si la carte n'en contient aucun
     */
    public PlayerSpawn getDefaultPlayerSpawn() {
        PlayerSpawn defaultSpawn = spawnsById.get("default");
        if (defaultSpawn != null) {
            return defaultSpawn;
        }
        return playerSpawns.isEmpty() ? null : playerSpawns.get(0);
    }

    /**
     * Retourne la liste non modifiable des entités chargées dans le monde.
     *
     * @return la liste des entités
     */
    public List<Entity> getEntities() {
        return entities;
    }

    /**
     * Retourne la liste non modifiable des zones de collision de la carte.
     *
     * @return les zones de collision
     */
    public List<CollisionZone> getCollisionZones() {
        return collisionZones;
    }
}
