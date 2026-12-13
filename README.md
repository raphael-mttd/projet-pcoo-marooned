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
marooned/
├── CONTRAT_INTERFACE.md        # Spécification Tiled, JSON et signatures du modèle
├── GEMINI.md                   # Directives du projet et règles POO
├── README.md                   # Présentation générale et organisation Git
├── assets/
│   ├── data/                   # Données externes JSON (extensibles sans recompilation)
│   │   ├── items.json          # Définition des objets (noix de coco, clé en os, coutelas, pièces du navire)
│   │   └── dialogues.json      # Arbres et séquences de dialogues des PNJ (ex. Barnaby)
│   └── maps/                   # Cartes Tiled (.tmx) et jeux de tuiles (.tsx) [à ajouter]
├── src/                        # Code source Java (package fr.uca.marooned)
│   └── fr/uca/marooned/
│       ├── engine/             # [Dev 1] Chargeur Tiled, Factory, lecteurs JSON, exceptions
│       ├── model/              # [Dev 2] Entités, logique métier, inventaire, IA (MoveStrategy)
│       ├── view/               # [Dev 3] Rendu LibGDX, caméra, HUD, animations
│       └── controller/         # [Dev 3] Gestion des entrées clavier/souris et boucle de jeu
└── test/                       # Tests unitaires JUnit 4
```

*(Note : la structure Java finale pourra être adaptée à un projet Gradle LibGDX standard `core/src/...` et `core/test/...` si nécessaire lors de l'initialisation du build.)*

---

## 3. Répartition de l'équipe (Trinôme)

| Rôle | Package principal | Responsabilités |
| :--- | :--- | :--- |
| **Développeur 1** | `fr.uca.marooned.engine` | Chargement des cartes `.tmx`, extraction des calques (`Ground`, `Collisions`, `Entities`), `EntityFactory`, parseurs JSON et exceptions personnalisées. |
| **Développeur 2** | `fr.uca.marooned.model` | Implémentation des entités (`Player`, `Monster`, `NPC`, `Door`, `Portal`, `WorldItem`), interfaces et stratégies de déplacement (`MoveStrategy`). |
| **Développeur 3** | `fr.uca.marooned.view` & `controller` | Rendu graphique LibGDX, caméra, interface de dialogue/inventaire et gestion des entrées utilisateur. |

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
