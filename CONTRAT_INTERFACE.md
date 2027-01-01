# Contrat d'Interface — Marooned: The Castaway's Escape

Ce document définit le contrat technique partagé entre les trois membres du trinôme :
- **Développeur 1 (`fr.uca.marooned.engine`)** : Chargement des cartes Tiled (`.tmx`), lecture des configurations externes (`.json`), instanciation dynamique des entités (`Factory`) et gestion des exceptions.
- **Développeur 2 (`fr.uca.marooned.model`)** : Logique métier des entités, inventaire, interactions, combats et stratégies de déplacement (IA).
- **Développeur 3 (`fr.uca.marooned.view`, `fr.uca.marooned.controller`, `fr.uca.marooned.physics` & `fr.uca.marooned.ui`)** : Rendu graphique LibGDX, animations, caméra, interface utilisateur, gestion des entrées et détection des collisions.

> **Règles d'architecture (UE PCOO) :**
> - **Séparation MVC stricte :** Le package `engine` et le package `model` ne doivent contenir **aucun** appel graphique LibGDX (`SpriteBatch`, `Texture`, `ShapeRenderer`, etc.).
> - **Extensibilité sans recompilation (*Data-Driven*) :** Aucun `enum` rigide ni gros `switch/case` pour les types d'entités, d'objets ou de stratégies. Tous les identifiants discriminants sont des `String` résolus dynamiquement via des registres (`Map<String, ...>`) et le polymorphisme.
> - **Encapsulation :** Tous les attributs d'instance des classes du modèle sont `private` (ou `protected` lorsque l'héritage le justifie), exposés via des accesseurs contrôlés.

---

## 1. Conventions des calques Tiled (`.tmx`)

Chaque carte Tiled doit respecter exactement la nomenclature de calques suivante (sensible à la casse) :

| Nom du calque | Type Tiled | Rôle | Consommation |
| :--- | :--- | :--- | :--- |
| `Ground` | *Tile Layer* (Calque de tuiles) | Sol et décor de base (sable, eau, rochers, planches, végétation). | Rendu visuel (`view`) et éventuellement propriétés de terrain. |
| `Walls` | *Tile Layer* (Calque de tuiles) | Murs et décor dessinés au-dessus du sol, derrière les personnages. | Rendu visuel (`view`). Le blocage vient du calque `Collisions`, pas de ces tuiles. |
| `Foreground` | *Tile Layer* (Calque de tuiles) | Décor dessiné devant les personnages (cimes des arbres, toits). | Rendu visuel (`view`). |
| `Collisions` | *Object Layer* (Calque d'objets) | Zones rectangulaires ou géométriques infranchissables (falaises, murs, récifs, coques d'épave). | Extrait par `engine` sous forme de boîtes englobantes (rectangles) dans `GameWorldData` pour la détection de collisions (`physics`, Développeur 3). |
| `Entities` | *Object Layer* (Calque d'objets) | Points d'apparition et objets interactifs instanciés dynamiquement par la `Factory`. | Lu par `engine`, converti en instances concrètes de `Entity` dans `GameWorldData`. |
| `Cutscene` | *Object Layer* (Calque d'objets) | Trajets de la scène de fin : lignes brisées (*polylines*) nommées `barnaby` et `boat`. | Lu par `view`. Obligatoire seulement sur la carte où se joue la fin. |
| `LitRooms` | *Object Layer* (Calque d'objets) | Salles éclairées d'une carte sombre : un rectangle par salle. Quand Edward y est, il voit toute la pièce (ex. l'arène du capitaine). | Lu par `view`. Facultatif, utile seulement si la carte a la propriété `dark`. |

`Ground`, `Walls` et `Foreground` doivent exister dans **chaque** carte, même vides : sinon `MapRenderer` refuse de l'afficher.

### Propriété personnalisée de la carte

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `dark` | `bool` | Non | `false` | `true` = carte sombre (ex. la grotte) : ce qui est derrière un mur du calque `Collisions` est assombri, ses monstres et objets ne sont pas affichés, et Edward voit mal au loin tant qu'il n'a pas l'objet `torch`. Lue par `view`. |

### Règles générales sur les objets Tiled (`Entities`)
- Les coordonnées `x`, `y`, `width` et `height` définissent la position et la boîte de collision initiale de l'entité.
- Le champ natif **`type`** (ou **`class`** selon la version de Tiled ≥ 1.9) détermine la clé utilisée par la `Factory` pour instancier la classe correspondante.
- Des calques de tuiles décoratifs supplémentaires (ex. `Shadows`) peuvent être ajoutés dans Tiled sans modifier le code de `engine`, mais ils ne s'affichent que si `MapRenderer` (`view`) les dessine.

---

## 2. Propriétés personnalisées des objets (`Entities`)

Les noms de types et de propriétés ci-dessous doivent être saisis à l'identique dans l'éditeur Tiled.

### 2.1 `PlayerSpawn`
Point d'apparition du joueur sur la carte.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `spawnId` | `string` | Non | `"default"` | Identifiant du point d'apparition (utile lors des transitions entre cartes via un `Portal`). |
| `maxHp` | `int` | Non | `100` | Points de vie initiaux/maximums si nouvelle partie. |
| `speed` | `float` | Non | `150.0` | Vitesse de déplacement de base (en pixels/seconde ou unités monde/seconde). |

### 2.2 `Monster`
Créature hostile peuplant l'île (ex. crabe géant, squelette pirate).

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `monsterType` | `string` | **Oui** | — | Identifiant du type de monstre (ex. `"skeleton"`, `"giant_crab"`). |
| `hp` | `int` | **Oui** | — | Points de vie de départ et maximums. |
| `speed` | `float` | **Oui** | — | Vitesse de déplacement. |
| `damage` | `int` | **Oui** | — | Dégâts infligés par attaque. |
| `strategy` | `string` | **Oui** | — | Clé de la `MoveStrategy` enregistrée (ex. `"patrol"`, `"chase"`, `"stationary"`). `MaroonedEntityFactory` ajoute `"patrol_vertical"` (de haut en bas), `"ambush"` (caché sous terre jusqu'à ce que le joueur approche), `"boss"` (charge jusqu'à un mur) et `"flee"` (s'enfuit quand le joueur approche, puis s'arrête, essoufflé). |
| `patrolRadius` | `float` | Non | `64.0` | Rayon de patrouille autour du point d'apparition. |
| `aggroRadius` | `float` | Non | `128.0` | Distance de détection du joueur. |
| `requiredWeaponId` | `string` | Non | `""` | Identifiant de la seule arme qui blesse ce monstre (ex. `"cutlass"`). Vide : toutes les attaques le blessent. |

### 2.3 `NPC`
Personnage non-joueur avec lequel le joueur peut dialoguer (ex. Barnaby).

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `npcId` | `string` | **Oui** | — | Identifiant unique du PNJ (ex. `"barnaby"`), relié à `assets/data/dialogues.json`. |
| `displayName` | `string` | **Oui** | — | Nom affiché dans l'interface de dialogue (ex. `"Barnaby"`). |
| `dialogueId` | `string` | Non | `npcId` | Identifiant de la séquence de dialogue initiale dans `dialogues.json`. |
| `strategy` | `string` | Non | `"stationary"` | Clé de la `MoveStrategy` du PNJ (ex. `"stationary"`, `"wander"`). |

Les indices d'un PNJ sont dans `assets/data/hints.json`, au même format que `dialogues.json`, sous l'identifiant `dialogueId` + `_hints`. L'`id` de chaque séquence est celui de l'objet à trouver.

### 2.4 `Item`
Objet ramassable posé dans le monde (instancié en `WorldItem`).

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `itemId` | `string` | **Oui** | — | Identifiant de l'objet dans `assets/data/items.json` (ex. `"coconut"`, `"bone_key"`, `"cutlass"`, `"ship_plank"`). |
| `quantity` | `int` | Non | `1` | Quantité ajoutée à l'inventaire lors du ramassage. |
| `respawn` | `bool` | Non | `false` | Indique si l'objet peut réapparaître après rechargement de la carte. |

Les objets de la grotte (`torch`) sont définis dans `assets/data/grotte_items.json`, au même format que `items.json`.

### 2.5 `Door`
Passage ou obstacle ouvrable, potentiellement verrouillé par un objet clé.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `doorId` | `string` | **Oui** | — | Identifiant unique de la porte (ex. `"fort_gate"`, `"cabin_door"`). |
| `locked` | `bool` | Non | `false` | Indique si la porte est initialement verrouillée. |
| `requiredItemId` | `string` | Conditionnel | `""` | Obligatoire si `locked == true`. Identifiant de l'objet requis (ex. `"bone_key"`). |
| `consumeKey` | `bool` | Non | `true` | Indique si l'objet requis est consommé lors du déverrouillage. |

Les collisions suivent le panneau pendant qu'il tourne. La porte ouverte reste un obstacle : son panneau est rangé contre le haut du passage, vers la droite. Le rectangle doit faire 32 x 64 pixels et fermer un passage qui va de gauche à droite.

### 2.6 `Portal`
Zone de transition permettant de changer de carte `.tmx`.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `targetMap` | `string` | **Oui** | — | Chemin relatif de la carte cible depuis `assets/` (ex. `"maps/grotte.tmx"`). |
| `targetSpawnId` | `string` | **Oui** | — | Valeur de `spawnId` visée sur la carte cible (ex. `"cave_entrance"`). |
| `requiresInteraction` | `bool` | Non | `false` | `false` = déclenchement au contact ; `true` = déclenchement sur action du joueur. |

### 2.7 `Boat`
Bateau de la scène de fin. Aucune propriété personnalisée : seules sa position et sa taille comptent. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, avec `registerCreator("Boat", ...)`.

### 2.8 `Campfire`
Feu de camp servant de point de reprise. Avec la touche d'interaction, le joueur s'y repose : il retrouve toute sa vie, et la partie est enregistrée. Après une mort, elle peut reprendre dans l'état où elle était à ce moment-là. Aucune propriété personnalisée : seules sa position et sa taille comptent. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

### 2.9 `GuardedItem`
Objet caché tant que ses gardiens sont en vie (ex. une pièce du bateau). Il apparaît quand ils sont tous vaincus, et se ramasse ensuite comme un `Item`. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `itemId` | `string` | **Oui** | — | Identifiant de l'objet, comme pour `Item`. |
| `guards` | `string` | **Oui** | — | ID Tiled des monstres qui le gardent, sur la même carte, séparés par des virgules (ex. `"53"` ou `"53, 54"`). |
| `dropped` | `bool` | Non | `false` | `true` = l'objet tombe là où meurt son gardien (le premier de la liste) ; `false` = il apparaît à sa place dans Tiled. Si le gardien a la stratégie `"flee"`, il tient l'objet entre ses pinces. |

### 2.10 `PressurePlate`
Dalle d'une énigme. Le joueur marche sur toutes les dalles de la carte dans le bon ordre pour ouvrir la `PuzzleGate`. Une erreur remet l'énigme à zéro. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `symbol` | `string` | **Oui** | — | Dessin de la dalle : `"sun"`, `"moon"`, `"star"` ou `"wave"`. |
| `order` | `int` | **Oui** | — | Place de la dalle dans la solution : 1, 2, 3... sans trou ni doublon. |

### 2.11 `PuzzleGate`
Grille qui bloque le passage jusqu'à ce que l'énigme de la carte soit résolue. Une seule énigme par carte : une grille, et au moins une `PressurePlate`. Le passage se libère quand la grille a fini de remonter. Aucune propriété personnalisée : seules sa position et sa taille comptent. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

### 2.12 `Sign`
Panneau que le joueur lit avec la touche d'interaction, autant de fois qu'il veut. Il bloque le passage. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `text` | `string` | **Oui** | — | Texte affiché dans la boîte de dialogue. |

### 2.13 `EscapeRope`
Corde qui ramène le joueur ailleurs (ex. devant l'entrée de la grotte) avec la touche d'interaction, autant de fois qu'il veut. Elle est cachée tant que ses gardiens sont en vie. C'est un `Portal` : elle utilise les mêmes propriétés pour la destination. Ce type est ajouté à la `Factory` par `MaroonedEntityFactory`, comme `Boat`.

| Propriété Tiled | Type Tiled | Obligatoire | Défaut | Description |
| :--- | :--- | :---: | :--- | :--- |
| `targetMap` | `string` | **Oui** | — | Carte de destination, comme pour `Portal`. |
| `targetSpawnId` | `string` | **Oui** | — | `spawnId` du point d'arrivée, comme pour `Portal`. |
| `guards` | `string` | **Oui** | — | ID Tiled des monstres qui la gardent, comme pour `GuardedItem`. |

---

## 3. Signatures minimales du package `fr.uca.marooned.model`

Les signatures ci-dessous constituent l'interface contractuelle que le Développeur 2 doit respecter et que le Développeur 1 utilise pour construire les entités depuis la `Factory`.

### 3.1 Interfaces de capacités et patron Stratégie

```java
package fr.uca.marooned.model;

/**
 * Contrat pour toute entité capable de se déplacer.
 */
public interface Movable {
    void move(float dx, float dy);
    float getSpeed();
    void setSpeed(float speed);
    MoveStrategy getMoveStrategy();
    void setMoveStrategy(MoveStrategy strategy);
}

/**
 * Contrat pour toute entité avec laquelle le joueur peut interagir.
 */
public interface Interactable {
    void interact(Player player);
    boolean canInteract(Player player);
    String getInteractionPrompt();
}

/**
 * Contrat pour toute entité possédant des points de vie.
 */
public interface Damageable {
    void takeDamage(int amount);
    void heal(int amount);
    int getHp();
    int getMaxHp();
    boolean isAlive();
}

/**
 * Patron Strategy pour le comportement de déplacement (IA ou joueur).
 */
public interface MoveStrategy {
    void updatePosition(Entity entity, float delta);
}
```

### 3.2 Classe de base `Entity`

```java
package fr.uca.marooned.model;

public abstract class Entity {
    // Attributs encapsulés (private / protected) :
    // id (String), type (String), x, y, width, height (float)

    protected Entity(String id, String type, float x, float y, float width, float height);

    public abstract void update(float delta);

    public String getId();
    public String getType();
    public float getX();
    public float getY();
    public float getWidth();
    public float getHeight();
    public void setPosition(float x, float y);
}
```

### 3.3 Entités concrètes du modèle

#### `Player`
```java
package fr.uca.marooned.model;

public class Player extends Entity implements Movable, Damageable {
    public Player(String id, float x, float y, float width, float height, int maxHp, float speed);

    // Implémentations de Entity, Movable, Damageable
    // Gestion d'inventaire (clés par itemId : String)
    public void addItem(String itemId, int quantity);
    public boolean hasItem(String itemId);
    public boolean removeItem(String itemId, int quantity);
    public int getItemQuantity(String itemId);

    // Effets des objets, lus dans items.json (healAmount, damageBonus, range)
    public void setItemEffects(int coconutHealAmount, int cutlassDamageBonus, float attackRange);
}
```

#### `Monster`
```java
package fr.uca.marooned.model;

public class Monster extends Entity implements Movable, Damageable {
    public Monster(String id, String monsterType, float x, float y, float width, float height,
                   int maxHp, float speed, int damage, MoveStrategy moveStrategy);

    public String getMonsterType();
    public int getDamage();
    public float getPatrolRadius();
    public void setPatrolRadius(float patrolRadius);
    public float getAggroRadius();
    public void setAggroRadius(float aggroRadius);
    public String getRequiredWeaponId();
    public void setRequiredWeaponId(String requiredWeaponId);
    public boolean canBeDamagedBy(String weaponId);
}
```

#### `NPC`
```java
package fr.uca.marooned.model;

public class NPC extends Entity implements Interactable {
    public NPC(String id, String npcId, String displayName, String dialogueId,
               float x, float y, float width, float height, MoveStrategy moveStrategy);

    public String getNpcId();
    public String getDisplayName();
    public String getDialogueId();
    public MoveStrategy getMoveStrategy();
}
```

#### `Door`
```java
package fr.uca.marooned.model;

public class Door extends Entity implements Interactable {
    public Door(String id, String doorId, float x, float y, float width, float height,
                boolean locked, String requiredItemId, boolean consumeKey);

    public String getDoorId();
    public boolean isLocked();
    public boolean isOpen();
    public String getRequiredItemId();
    public boolean isConsumeKey();
    public boolean unlock(Player player);
}
```

#### `Portal`
```java
package fr.uca.marooned.model;

public class Portal extends Entity implements Interactable {
    public Portal(String id, float x, float y, float width, float height,
                  String targetMap, String targetSpawnId, boolean requiresInteraction);

    public String getTargetMap();
    public String getTargetSpawnId();
    public boolean isRequiresInteraction();
}
```

#### `WorldItem`
```java
package fr.uca.marooned.model;

public class WorldItem extends Entity implements Interactable {
    public WorldItem(String id, String itemId, int quantity, boolean respawn,
                     float x, float y, float width, float height);

    public String getItemId();
    public int getQuantity();
    public boolean isRespawn();
    public boolean isCollected();
}
```

---

## 4. Sortie du moteur (`fr.uca.marooned.engine`)

Le moteur (`engine`) expose un conteneur de données pur (sans logique de rendu) ainsi que des exceptions vérifiées (*checked exceptions*) :

- **`GameWorldData`** : Conteneur encapsulant les données chargées d'une carte :
  - le joueur ou les points d'apparition (`PlayerSpawn`),
  - la liste des entités instanciées (`List<Entity>`),
  - la liste des zones de collision extraites du calque `Collisions`,
  - les métadonnées de la carte (largeur, hauteur, taille des tuiles).
- **`MapLoadingException extends Exception`** : Levée lors d'un échec de chargement d'un fichier `.tmx`, d'un calque obligatoire manquant (`Ground`, `Collisions`, `Entities`) ou d'une propriété Tiled invalide/absente.
- **`DataParsingException extends Exception`** : Levée lors d'un fichier `.json` introuvable, mal formé ou contenant des champs requis manquants.
