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

---

## 2. Architecture des dossiers

```text
projet-pcoo-marooned/
├── CONTRAT_INTERFACE.md            # Spécification Tiled, JSON et signatures du modèle
├── README.md                       # Présentation générale et organisation Git
├── projet_pcoo.md                  # Scénario et cahier des charges
└── projet_pcoo/                    # Projet Gradle LibGDX
    ├── POUR_TESTER_LE_JEU.md       # Commandes pour lancer et tester le jeu
    ├── assets/
    │   ├── data/                   # items.json et dialogues.json
    │   ├── maps/                   # Cartes Tiled (.tmx) et tuiles (tiles.png)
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
| `controller` | `PlayerController` | Traduit le clavier en déplacement et en demande d'interaction. |
| `controller` | `InteractionController` | Trouve l'élément à portée et interagit avec lui (touche `E`). |
| `controller` | `DialogueController` | Choisit ce que dit un PNJ et retient où en est la conversation. |
| `controller` | `EndingController` | Enchaîne les étapes de la scène de fin. |
| `controller` | `Cutscene` | Déplace une entité et ses passagers le long d'un trajet. |
| `physics` | `CollisionSystem` | Empêche de traverser les murs et de sortir de la carte. |
| `view` | `GameScreen` | Coordonne tous ces objets, à chaque image. |
| `view` | `WorldRenderer` | Dessine la carte et son contenu, dans le bon ordre. |
| `view` | `MapRenderer` | Dessine les calques de tuiles et lit les trajets Tiled. |
| `view` | `EntityRenderer` | Dessine chaque entité. |
| `view` | `WalkAnimation` | Choisit l'image de marche d'un personnage. |
| `view` | `MapTransition` | Fait défiler l'ancienne carte vers la nouvelle. |
| `ui` | `Hud` | Affiche la barre de vie et l'inventaire. |
| `ui` | `DialogBox` | Affiche les dialogues et l'aide « E : ... ». |
| `ui` | `ScreenManager` | Passe d'un écran à l'autre (menu, jeu, game over, victoire). |
| `ui` | `MessageScreen` | Écran simple : un titre, un texte et deux touches. |
| `ui` | `ScreenFade` | Dessine le fondu au noir. |

### Ajouter du contenu sans recompiler

- **Une carte** : un nouveau fichier `.tmx`, relié par un objet `Portal`.
- **Un objet à ramasser** : une entrée dans `items.json`, une image
  `sprites/<identifiant>.png` et un objet `Item` dans Tiled.
- **Un dialogue** : une séquence dans `dialogues.json`. `requiredItems` la réserve au
  joueur qui possède certains objets.
- **Un trajet de la scène de fin** : une ligne brisée dans le calque Tiled `Cutscene`.

### Alléger `GameScreen`

`GameScreen` dessinait le monde, gérait les portails et dirigeait la scène de fin. Le
dessin est maintenant dans `WorldRenderer` et la scène de fin dans `EndingController` :
la classe est passée de 448 à 340 lignes. On sait ainsi où chercher un problème, et on
peut modifier la fin du jeu sans toucher à l'affichage.

`GameScreen` garde encore le chargement des cartes et des fichiers JSON, qui pourrait
être sorti à son tour.
