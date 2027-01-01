package fr.uca.marooned.engine.factory;

import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.world.PlayerSpawn;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.MoveStrategy;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.Portal;
import fr.uca.marooned.model.WorldItem;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * Fabrique extensible d'entités du jeu à partir d'objets Tiled.
 * <p>
 * S'appuie exclusivement sur des registres dynamiques ({@link Map}) associant
 * chaque type Tiled à un {@link EntityCreator} et chaque clé de stratégie à un
 * fournisseur de {@link MoveStrategy}, sans aucun {@code enum} ni {@code switch/case}.
 * De nouveaux types d'entités ou stratégies peuvent ainsi être enregistrés à
 * l'exécution sans modifier le code de la fabrique.
 * </p>
 *
 * @author Raphael (Équipe Marooned)
 * @version 1.0
 */
public class EntityFactory {

    private static final int DEFAULT_PLAYER_MAX_HP = 100;
    private static final float DEFAULT_PLAYER_SPEED = 150.0f;
    private static final float DEFAULT_PATROL_RADIUS = 64.0f;
    private static final float DEFAULT_AGGRO_RADIUS = 128.0f;
    private static final String DEFAULT_STRATEGY_STATIONARY = "stationary";

    private final Map<String, EntityCreator> creators;
    private final Map<String, Supplier<MoveStrategy>> strategySuppliers;

    /**
     * Construit une fabrique initialisée avec les créateurs standards du contrat
     * d'interface ({@code PlayerSpawn}, {@code Monster}, {@code NPC}, {@code Item},
     * {@code Door}, {@code Portal}) et la stratégie par défaut {@code "stationary"}.
     */
    public EntityFactory() {
        this.creators = new LinkedHashMap<>();
        this.strategySuppliers = new LinkedHashMap<>();
        registerDefaultMoveStrategies();
        registerDefaultCreators();
    }

    /**
     * Enregistre ou remplace dynamiquement le créateur associé à un type Tiled.
     *
     * @param type    nom du type Tiled (ex. {@code "Monster"}, {@code "Trap"})
     * @param creator implémentation fonctionnelle chargée d'instancier l'entité
     */
    public void registerCreator(String type, EntityCreator creator) {
        if (type == null || type.trim().isEmpty()) {
            throw new IllegalArgumentException("Le type d'entité à enregistrer ne peut pas être vide.");
        }
        if (creator == null) {
            throw new IllegalArgumentException("Le créateur d'entité ne peut pas être null.");
        }
        creators.put(type, creator);
    }

    /**
     * Indique si un créateur est enregistré pour le type Tiled donné.
     *
     * @param type nom du type Tiled recherché
     * @return {@code true} si le type est pris en charge, {@code false} sinon
     */
    public boolean hasCreator(String type) {
        return type != null && creators.containsKey(type);
    }

    /**
     * Retourne l'ensemble non modifiable des types Tiled actuellement enregistrés.
     *
     * @return les noms des types supportés
     */
    public Set<String> getRegisteredTypes() {
        return Collections.unmodifiableSet(creators.keySet());
    }

    /**
     * Enregistre ou remplace dynamiquement un fournisseur de stratégie de déplacement.
     *
     * @param strategyKey clé de stratégie configurée dans Tiled (ex. {@code "patrol"}, {@code "chase"})
     * @param supplier    fournisseur produisant une nouvelle instance de {@link MoveStrategy}
     */
    public void registerMoveStrategy(String strategyKey, Supplier<MoveStrategy> supplier) {
        if (strategyKey == null || strategyKey.trim().isEmpty()) {
            throw new IllegalArgumentException("La clé de stratégie ne peut pas être vide.");
        }
        if (supplier == null) {
            throw new IllegalArgumentException("Le fournisseur de MoveStrategy ne peut pas être null.");
        }
        strategySuppliers.put(strategyKey, supplier);
    }

    /**
     * Indique si une stratégie de déplacement est enregistrée sous cette clé.
     *
     * @param strategyKey clé de stratégie recherchée
     * @return {@code true} si la stratégie est enregistrée, {@code false} sinon
     */
    public boolean hasMoveStrategy(String strategyKey) {
        return strategyKey != null && strategySuppliers.containsKey(strategyKey);
    }

    /**
     * Résout et instancie une {@link MoveStrategy} à partir de sa clé Tiled.
     *
     * @param strategyKey clé de stratégie lue dans Tiled
     * @return l'instance de {@link MoveStrategy} correspondante
     * @throws MapLoadingException si la clé est vide ou ne correspond à aucune stratégie enregistrée
     */
    public MoveStrategy resolveMoveStrategy(String strategyKey) throws MapLoadingException {
        if (strategyKey == null || strategyKey.trim().isEmpty()) {
            throw new MapLoadingException("La clé de stratégie de déplacement ne peut pas être vide.");
        }
        Supplier<MoveStrategy> supplier = strategySuppliers.get(strategyKey);
        if (supplier == null) {
            throw new MapLoadingException(
                    "Stratégie de déplacement inconnue : '" + strategyKey + "'.");
        }
        MoveStrategy strategy = supplier.get();
        if (strategy == null) {
            throw new MapLoadingException(
                    "Le fournisseur de la stratégie '" + strategyKey + "' a retourné null.");
        }
        return strategy;
    }

    /**
     * Instancie une entité du modèle à partir des données d'un objet Tiled.
     *
     * @param data données et propriétés personnalisées de l'objet Tiled
     * @return l'entité instanciée
     * @throws MapLoadingException si les données sont nulles, si le type est inconnu
     *                             ou si une propriété obligatoire est manquante/invalide
     */
    public Entity createEntity(TiledObjectData data) throws MapLoadingException {
        if (data == null) {
            throw new MapLoadingException("Les données de l'objet Tiled ne peuvent pas être null.");
        }
        String type = data.getType();
        if (type == null || type.trim().isEmpty()) {
            throw new MapLoadingException(
                    "Type Tiled manquant sur l'objet id='" + data.getId() + "'.");
        }
        EntityCreator creator = creators.get(type);
        if (creator == null) {
            throw new MapLoadingException(
                    "Type d'entité Tiled inconnu : '" + type + "' (objet id='" + data.getId() + "').");
        }
        return creator.create(data);
    }

    /**
     * Construit un descripteur {@link PlayerSpawn} à partir d'un objet Tiled
     * de type {@code PlayerSpawn}.
     *
     * @param data données brutes de l'objet Tiled
     * @return le point d'apparition validé
     * @throws MapLoadingException si les données sont nulles ou si une propriété numérique est invalide
     */
    public PlayerSpawn createPlayerSpawn(TiledObjectData data) throws MapLoadingException {
        if (data == null) {
            throw new MapLoadingException("Les données du point PlayerSpawn ne peuvent pas être null.");
        }
        String spawnId = data.getOptionalString("spawnId", "default");
        int maxHp = data.getOptionalInt("maxHp", DEFAULT_PLAYER_MAX_HP);
        if (maxHp <= 0) {
            throw new MapLoadingException(
                    "La propriété 'maxHp' doit être strictement positive sur PlayerSpawn '" + spawnId + "'.");
        }
        float speed = data.getOptionalFloat("speed", DEFAULT_PLAYER_SPEED);
        if (speed < 0.0f) {
            throw new MapLoadingException(
                    "La propriété 'speed' doit être positive ou nulle sur PlayerSpawn '" + spawnId + "'.");
        }
        return new PlayerSpawn(
                spawnId, data.getX(), data.getY(), data.getWidth(), data.getHeight(), maxHp, speed);
    }

    private void registerDefaultMoveStrategies() {
        registerMoveStrategy(DEFAULT_STRATEGY_STATIONARY, () -> (entity, delta) -> {
            // Entité immobile : aucun déplacement appliqué
        });
    }

    private void registerDefaultCreators() {
        registerCreator("PlayerSpawn", this::createPlayerFromTiled);
        registerCreator("Monster", this::createMonster);
        registerCreator("NPC", this::createNpc);
        registerCreator("Item", this::createWorldItem);
        registerCreator("Door", this::createDoor);
        registerCreator("Portal", this::createPortal);
    }

    private Player createPlayerFromTiled(TiledObjectData data) throws MapLoadingException {
        PlayerSpawn spawn = createPlayerSpawn(data);
        String playerId = !data.getId().trim().isEmpty() ? data.getId() : spawn.getSpawnId();
        return new Player(
                playerId,
                spawn.getX(),
                spawn.getY(),
                spawn.getWidth(),
                spawn.getHeight(),
                spawn.getMaxHp(),
                spawn.getSpeed());
    }

    private Monster createMonster(TiledObjectData data) throws MapLoadingException {
        String monsterType = data.getRequiredString("monsterType");
        int hp = data.getRequiredInt("hp");
        if (hp <= 0) {
            throw new MapLoadingException(
                    "La propriété 'hp' d'un Monster doit être strictement positive (id='" + data.getId() + "').");
        }
        float speed = data.getRequiredFloat("speed");
        if (speed < 0.0f) {
            throw new MapLoadingException(
                    "La propriété 'speed' d'un Monster doit être positive ou nulle (id='" + data.getId() + "').");
        }
        int damage = data.getRequiredInt("damage");
        if (damage < 0) {
            throw new MapLoadingException(
                    "La propriété 'damage' d'un Monster doit être positive ou nulle (id='" + data.getId() + "').");
        }
        String strategyKey = data.getRequiredString("strategy");
        MoveStrategy moveStrategy = resolveMoveStrategy(strategyKey);

        float patrolRadius = data.getOptionalFloat("patrolRadius", DEFAULT_PATROL_RADIUS);
        float aggroRadius = data.getOptionalFloat("aggroRadius", DEFAULT_AGGRO_RADIUS);

        Monster monster = new Monster(
                data.getId(),
                monsterType,
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight(),
                hp,
                speed,
                damage,
                moveStrategy);
        monster.setPatrolRadius(patrolRadius);
        monster.setAggroRadius(aggroRadius);
        monster.setRequiredWeaponId(data.getOptionalString("requiredWeaponId", ""));
        return monster;
    }

    private NPC createNpc(TiledObjectData data) throws MapLoadingException {
        String npcId = data.getRequiredString("npcId");
        String displayName = data.getRequiredString("displayName");
        String dialogueId = data.getOptionalString("dialogueId", npcId);
        String strategyKey = data.getOptionalString("strategy", DEFAULT_STRATEGY_STATIONARY);
        MoveStrategy moveStrategy = resolveMoveStrategy(strategyKey);

        return new NPC(
                data.getId(),
                npcId,
                displayName,
                dialogueId,
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight(),
                moveStrategy);
    }

    private WorldItem createWorldItem(TiledObjectData data) throws MapLoadingException {
        String itemId = data.getRequiredString("itemId");
        int quantity = data.getOptionalInt("quantity", 1);
        if (quantity < 1) {
            throw new MapLoadingException(
                    "La propriété 'quantity' d'un Item doit être >= 1 (id='" + data.getId() + "').");
        }
        boolean respawn = data.getOptionalBoolean("respawn", false);

        return new WorldItem(
                data.getId(),
                itemId,
                quantity,
                respawn,
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight());
    }

    private Door createDoor(TiledObjectData data) throws MapLoadingException {
        String doorId = data.getRequiredString("doorId");
        boolean locked = data.getOptionalBoolean("locked", false);
        String requiredItemId = locked
                ? data.getRequiredString("requiredItemId")
                : data.getOptionalString("requiredItemId", "");
        boolean consumeKey = data.getOptionalBoolean("consumeKey", true);

        return new Door(
                data.getId(),
                doorId,
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight(),
                locked,
                requiredItemId,
                consumeKey);
    }

    private Portal createPortal(TiledObjectData data) throws MapLoadingException {
        String targetMap = data.getRequiredString("targetMap");
        String targetSpawnId = data.getRequiredString("targetSpawnId");
        boolean requiresInteraction = data.getOptionalBoolean("requiresInteraction", false);

        return new Portal(
                data.getId(),
                data.getX(),
                data.getY(),
                data.getWidth(),
                data.getHeight(),
                targetMap,
                targetSpawnId,
                requiresInteraction);
    }
}
