# Marooned: The Castaway's Escape

Projet de développement d'un moteur de jeu 2D extensible réalisé avec **LibGDX** et **Tiled** dans le cadre de l'UE **PCOO** (L3 Informatique — Université Côte d'Azur).

---

## 1. Présentation du projet

Dans **Marooned: The Castaway's Escape**, le joueur incarne un marin naufragé sur une île peuplée de créatures hostiles et de ruines oubliées. Pour s'échapper, il doit explorer différentes zones, interagir avec les survivants (comme Barnaby), affronter des monstres, récupérer des vivres et des clés, et réunir les pièces nécessaires à la réparation de son embarcation.

### Objectifs techniques et POO
- **Architecture MVC stricte :** Séparation nette entre le moteur de chargement (`engine`), la logique métier (`model`), le rendu (`view`) et les entrées (`controller`).
- **Extensibilité sans recompilation (*Data-Driven*) :** L'ajout de nouvelles cartes (`.tmx`), de nouveaux objets (`items.json`), de dialogues (`dialogues.json`) ou de types d'entités se fait par configuration externe et polymorphisme (patron *Factory* avec registres dynamiques `Map<String, ...>`, patron *Strategy* pour les déplacements).
- **Gestion robuste des erreurs :** Utilisation d'exceptions vérifiées personnalisées (`MapLoadingException`, `DataParsingException`) et fermeture systématique des ressources (`try-with-resources`).
- **Tests unitaires :** Couverture des cas nominaux et limites avec **JUnit 4** (méthodes BICEP et CORRECT).

### Lancer le jeu
Depuis la racine du dépôt :
```bash
cd projet_pcoo
./gradlew lwjgl3:run
```
Sous Windows : `.\gradlew.bat lwjgl3:run`

Pour lancer les tests : `./gradlew test`

### Commandes du jeu

| Touche | Action |
| :--- | :--- |
| `ZQSD` ou flèches | Se déplacer |
| `E` | Parler, ramasser, ouvrir, accepter, se reposer |
| `X` | Refuser |
| `1`, `2`, `3` | Choisir une réponse |
| `Espace` | Attaquer |
| `F` | Manger une noix de coco pour se soigner |
| `G` | Afficher ou cacher l'aide |
| `Échap` | Pause |

---

## 2. Architecture des dossiers

```text
projet-pcoo-marooned/
├── CONTRAT_INTERFACE.md            # Spécification Tiled, JSON et signatures du modèle
├── README.md                       # Présentation générale et organisation Git
├── projet_pcoo.md                  # Scénario et cahier des charges
└── projet_pcoo/                    # Projet Gradle LibGDX
    ├── README.md                   # Cartes du jeu et commandes Gradle
    ├── assets/
    │   ├── data/                   # Objets, dialogues et indices (.json)
    │   ├── maps/                   # Cartes Tiled (.tmx) et leurs tuiles (.png)
    │   └── sprites/                # Images des personnages et des objets
    ├── core/src/main/java/fr/uca/marooned/
    │   ├── engine/                 # [Dev 1] Chargeur Tiled, Factory, lecteurs JSON, exceptions
    │   ├── model/                  # [Dev 2] Entités, inventaire, IA (MoveStrategy)
    │   ├── controller/             # [Dev 3] Clavier, interactions, dialogues, scène de fin
    │   ├── physics/                # [Dev 3] Collisions
    │   ├── ui/                     # [Dev 3] HUD, boîte de dialogue, menus
    │   └── view/                   # [Dev 3] Rendu de la carte et des personnages, caméra
    ├── core/src/test/java/         # Tests unitaires JUnit 4
    └── lwjgl3/                     # Lanceur pour ordinateur
```

---

## 3. Répartition de l'équipe (Trinôme)

| Rôle | Package principal | Responsabilités |
| :--- | :--- | :--- |
| **Développeur 1** | `fr.uca.marooned.engine` | Chargement des cartes `.tmx`, extraction des calques (`Ground`, `Collisions`, `Entities`), `EntityFactory`, parseurs JSON et exceptions personnalisées. |
| **Développeur 2** | `fr.uca.marooned.model` | Implémentation des entités (`Player`, `Monster`, `NPC`, `Door`, `Portal`, `WorldItem`), interfaces et stratégies de déplacement (`MoveStrategy`). |
| **Développeur 3** | `fr.uca.marooned.view`, `controller`, `physics` & `ui` | Rendu graphique LibGDX, caméra, interface de dialogue/inventaire, menus, collisions et gestion des entrées utilisateur. |

Pour toute modification touchant les calques Tiled, les fichiers JSON ou les signatures publiques du modèle, se référer à [`CONTRAT_INTERFACE.md`](CONTRAT_INTERFACE.md).

---

## 4. Organisation Git et workflow

Le dépôt suit un modèle de branches strict pour garantir la stabilité du code commun :

- **`main`** : Branche de production stable (version de rendu final). **Aucun commit direct** n'est autorisé sur `main`.
- **`develop`** : Branche d'intégration commune des trois développeurs. Les merges vers `develop` se font uniquement après compilation et validation des tests unitaires JUnit 4.
- **`feat/*`** : Branches de travail isolées par développeur et par fonctionnalité :
  - `feat/dev1-tiled-engine` — Travaux du Développeur 1 (chargement Tiled, Factory, JSON, exceptions).
  - `feat/dev2-*` — Travaux du Développeur 2 (modèle et IA).
  - `feat/dev3-*` — Travaux du Développeur 3 (vue et contrôleur).

### Convention de commits
Les messages de commit suivent le format conventionnel en français :
- `feat(engine): ...` pour une nouvelle fonctionnalité,
- `test(engine): ...` pour l'ajout ou la mise à jour de tests JUnit 4,
- `docs(...): ...` pour la documentation et les contrats d'interface,
- `fix(...): ...` pour une correction de bogue.

---

## 5. Vue, contrôleur, collisions et interface

Ces packages sont découpés en classes au rôle précis, selon le principe de
responsabilité unique (le « S » de SOLID).

| Package | Classe | Rôle |
| :--- | :--- | :--- |
| `controller` | `PlayerController` | Traduit le clavier en déplacements et en actions. |
| `controller` | `InteractionController` | Trouve l'élément à portée et interagit avec lui (touche `E`). |
| `controller` | `AttackController` | Gère les coups d'Edward : choisit le monstre visé et limite la cadence. |
| `controller` | `HealController` | Fait manger une noix de coco pour se soigner (touche `F`). |
| `controller` | `MonsterController` | Fait bouger et reculer les monstres, et blesse Edward à leur contact. |
| `controller` | `TargetedStrategy` | Interface : une stratégie qui réagit à une cible (embuscade, boss, fuite). |
| `controller` | `SpawnPatrolStrategy` | Patrouille autour du point de départ (crabes). |
| `controller` | `FleeMoveStrategy` | S'enfuit quand Edward approche (crabe voleur). |
| `controller` | `AmbushMoveStrategy` | Attend sous terre, puis poursuit Edward (squelettes). |
| `controller` | `BossMoveStrategy` | Marche, charge tout droit, puis récupère (capitaine squelette). |
| `controller` | `PuzzleController` | Vérifie l'ordre des dalles et ouvre la grille. |
| `controller` | `RewardController` | Fait apparaître ce qui est gardé, une fois les gardiens vaincus. |
| `controller` | `OpeningController` | Ouvre les portes et les grilles petit à petit. |
| `controller` | `DialogueController` | Choisit ce que dit un PNJ et retient où en est la conversation. |
| `controller` | `DialogView` | Interface : ce que `DialogueController` attend de l'affichage. |
| `controller` | `PauseController` | Gère les choix du menu pause. |
| `controller` | `FadeController` | Calcule le fondu au noir, à l'apparition et à la mort d'Edward. |
| `controller` | `EndingController` | Enchaîne les étapes de la scène de fin. |
| `controller` | `Cutscene` | Déplace une entité et ses passagers le long d'un trajet. |
| `controller` | `GameState` | Photo de la partie prise à un feu de camp (patron *Memento*). |
| `controller` | `WorldState` | Photo de ce que le joueur a changé sur une carte. |
| `controller` | `MaroonedEntityFactory` | La fabrique du moteur, avec les types et les stratégies propres au jeu. |
| `controller` | `GameDataLoader` | Charge les cartes, les objets et les dialogues. |
| `physics` | `CollisionSystem` | Empêche de traverser les murs et de sortir de la carte. Donne aussi la place et le centre d'une entité. |
| `view` | `GameScreen` | Coordonne tous ces objets, à chaque image. |
| `view` | `WorldRenderer` | Dessine la carte et son contenu, dans le bon ordre. |
| `view` | `MapRenderer` | Dessine les calques de tuiles et lit les trajets Tiled. |
| `view` | `EntityRenderer` | Dessine chaque entité. |
| `view` | `WalkAnimation` | Choisit l'image de marche d'un personnage. |
| `view` | `Facing` | Les 8 directions dans lesquelles un personnage peut regarder. |
| `view` | `MonsterFacings` | Retient de quel côté regarde chaque monstre. |
| `view` | `MapTransition` | Fait défiler l'ancienne carte vers la nouvelle. |
| `view` | `SightRenderer` | Assombrit ce qu'Edward ne voit pas dans la grotte. |
| `view` | `ShadowCaster` | Calcule ce que les murs cachent. |
| `view` | `WindRenderer` | Fait passer des rafales de vent sur l'écran. |
| `view` | `Gust` | Une rafale de vent et son trajet. |
| `view` | `ScreenShake` | Fait trembler l'écran. |
| `ui` | `ScreenManager` | Passe d'un écran à l'autre et garde la dernière sauvegarde. |
| `ui` | `MessageScreen` | Écran simple : un titre, un texte et une action par touche. |
| `ui` | `ScreenOverlay` | Classe mère de ce qui se dessine par-dessus le jeu : repère fixe et outils de dessin. |
| `ui` | `Hud` | Affiche la vie, les objets et les pièces du bateau. |
| `ui` | `BossBar` | Affiche le nom et la vie du boss. |
| `ui` | `DialogBox` | Affiche les dialogues et l'aide « E : ... ». |
| `ui` | `KeyHelp` | Affiche l'aide aux touches (touche `G`). |
| `ui` | `PauseMenu` | Dessine le menu pause. |
| `ui` | `ScreenFade` | Dessine le fondu au noir. |

### Ajouter du contenu sans recompiler

- **Une carte** : un nouveau fichier `.tmx`, relié par un objet `Portal`.
- **Un objet à ramasser** : une entrée dans `items.json`, une image
  `sprites/<identifiant>.png` et un objet `Item` dans Tiled.
- **L'effet d'un objet** : dans `items.json`, `healAmount` pour le soin de la noix de coco,
  `damageBonus` et `range` pour le coutelas.
- **Un dialogue** : une séquence dans `dialogues.json`. `requiredItems` la réserve au
  joueur qui possède certains objets.
- **Un trajet de la scène de fin** : une ligne brisée dans le calque Tiled `Cutscene`.

### Alléger `GameScreen`

`GameScreen` dessinait le monde, gérait les portails et dirigeait la scène de fin. Le
dessin est maintenant dans `WorldRenderer` et la scène de fin dans `EndingController` :
on sait ainsi où chercher un problème, et on peut modifier la fin du jeu sans toucher à
l'affichage.

Le chargement des cartes et des fichiers JSON est dans `GameDataLoader`, et les types
d'entités propres au jeu dans `MaroonedEntityFactory`. Comme ces deux classes n'affichent
rien, on peut les tester avec les vraies cartes.
