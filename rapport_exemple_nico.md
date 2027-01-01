# Rapport PCOO – Marooned: The Castaway's Escape

> Brouillon. Les `[crochets]` sont à compléter.

## 1. Présentation du jeu

Marooned est un jeu d'aventure 2D vu de dessus, écrit en Java 17 avec LibGDX et Tiled. Edward, abandonné sur une île, doit retrouver les trois pièces d'un bateau pour s'enfuir. Il explore la plage et ses environs, échange des noix de coco avec l'ermite Barnaby contre un coutelas et une clé, traverse une grotte sombre, résout une énigme de dalles et affronte le capitaine squelette.

*[Captures : plage, grotte, boss]*

## 2. Architecture

Le code suit le modèle **MVC** :

| Package | Rôle |
|---|---|
| `model` | Entités et règles du jeu, sans aucune dépendance à LibGDX |
| `view`, `ui` | Affichage du monde, interface, menus |
| `controller` | Clavier, combats, dialogues, énigmes |
| `physics` | Collisions |
| `engine` | Lecture des cartes Tiled et des fichiers JSON |

Les contrôleurs n'importent aucune classe de `view` ni de `ui`. Par exemple, `DialogueController` ne connaît que l'interface `DialogView`, implémentée par `DialogBox`.

*[Diagramme de classes]*

## 3. Répartition du travail

- **Raphaël, moteur de cartes et données** : `TiledMapParser`, `EntityFactory`, lecture du JSON, exceptions personnalisées.
- **Bastien, modèle et gameplay** : `Entity`, `Player`, `Monster`, interfaces, premières stratégies de déplacement. *[à relire par Bastien]*
- **[Nom], vue, contrôleurs et physique** : rendu, caméra, interface, collisions, combats, énigmes, sauvegarde, ainsi que quelques entités ajoutées au modèle (`Boat`, `Campfire`, `PressurePlate`…).

Les formats et les signatures communes sont fixés dans `CONTRAT_INTERFACE.md`, ce qui nous a permis de travailler en parallèle.

**Modifications faites en l'absence de Bastien et Raphaël.** Ils avaient prévu quelques changements dans leur partie, mais n'étaient pas disponibles. Je les ai donc faits à leur place, en les prévenant :
- pour Bastien : `Player` utilise les effets des objets écrits dans `items.json` ;
- pour Raphaël : les répliques de Barnaby sur l'échange, et deux tests qui échouaient sous Linux.

**Utilisation d'un LLM (ma partie).** J'ai utilisé un LLM, qui a écrit une grande partie du code et des tests, et m'a aidé à rédiger ce rapport. J'ai dirigé le travail : les idées de jeu, l'ordre des étapes, les essais en jeu et les corrections à faire. Pour l'architecture, j'ai fixé les exigences (respect du MVC et du contrat, patrons de conception, code factorisé), puis choisi parmi les solutions proposées. Par exemple, j'ai refusé une première version de la sauvegarde au feu de camp, mal conçue, ce qui a mené au patron Memento. *[à relire et compléter]*

## 4. Concepts objet et patrons de conception

**Héritage et interfaces.** Les éléments du jeu héritent de la classe abstraite `Entity`. Les interfaces `Movable`, `Damageable`, `Interactable` et `Guarded` décrivent ce qu'ils savent faire.

L'interface suit la même idée : l'inventaire, les dialogues, le menu pause, l'aide, la barre du boss et le fondu héritent de `ScreenOverlay`. Cette classe abstraite prépare le repère fixe de l'écran et les outils de dessin, puis les libère. Avant, chaque classe recopiait ce code.

**Polymorphisme.** PNJ, portes, objets, panneaux et bateau sont des `Interactable`. `InteractionController` appelle `interact()` sans connaître la classe exacte, et ce contrôleur unique a remplacé du code dupliqué.

**Strategy.** Chaque monstre possède une `MoveStrategy` : patrouille, poursuite, embuscade (`AmbushMoveStrategy`), fuite (`FleeMoveStrategy`) ou boss (`BossMoveStrategy`). Un nouveau comportement est une nouvelle classe, sans long `switch`.

Les stratégies qui réagissent à Edward (embuscade, fuite, boss) implémentent `TargetedStrategy`, qui étend `MoveStrategy`. `MonsterController` leur donne la cible, la distance de réaction et les murs avec un seul appel à `setTarget()`, sans savoir de laquelle il s'agit. Avant, il testait chaque classe une par une : il fallait donc le modifier à chaque nouveau monstre de ce genre.

**Factory.** `EntityFactory` crée les entités d'après leur type dans Tiled. `registerCreator("Boat", …)` ajoute un type sans modifier la fabrique : c'est le principe ouvert/fermé. `MaroonedEntityFactory` en hérite et y ajoute les types et les stratégies propres au jeu.

**Memento.** Au feu de camp, `GameScreen` crée un `GameState` immuable, conservé par `ScreenManager`. À la mort d'Edward, une partie neuve est remise dans cet état.

## 5. Un jeu extensible sans recompiler

- **Cartes** : un `Portal` placé dans Tiled suffit à relier une nouvelle carte.
- **Monstres** : vie, dégâts, stratégie et arme nécessaire se règlent dans Tiled.
- **Objets et dialogues** : ils sont décrits dans des fichiers JSON. Le soin de la noix de coco, le bonus et la portée du coutelas s'y règlent aussi.
- **Interface** : l'image d'un objet est trouvée grâce à son identifiant.

Limite : un comportement vraiment nouveau demande toujours une classe Java.

## 6. Points techniques

**Collisions.** Edward est un rectangle repoussé hors des murs. Il s'accrochait à la jonction de deux murs : on traite maintenant d'abord le mur le plus recouvert. `CollisionSystem` donne aussi le rectangle (`boxOf()`) et le centre (`centerOf()`) d'une entité : ces calculs étaient recopiés dans plusieurs classes.

**Lumière dans la grotte.** `ShadowCaster` calcule les zones cachées par les murs. L'ombre est calculée depuis 16 points proches, ce qui donne un bord flou.

**Erreurs.** `MapLoadingException` et `DataParsingException` signalent les fichiers absents ou invalides.

## 7. Tests

Le projet compte 29 classes de test et 211 tests JUnit 4. `GameDataLoaderTest` charge les vraies cartes et vérifie que chaque portail mène quelque part. Une fausse vue, `FakeDialogView`, permet de tester les dialogues sans affichage. Tous passent.

Nous avons aussi joué une partie complète. Tester le `.jar` hors de l'IDE avait révélé un bug de chargement, corrigé ensuite.

## 8. Difficultés et améliorations

- **`GameScreen` trop gros** : le dessin est passé dans `WorldRenderer`, la scène de fin dans `EndingController`, et le chargement des fichiers dans `GameDataLoader`. Il reste une classe centrale (483 lignes), à découper davantage.
- **`instanceof` restants** : quelques-uns subsistent, par exemple pour les portails.
- **Améliorations possibles** : le son, d'autres régions de l'île et une sauvegarde sur disque (elle est aujourd'hui en mémoire).

## 9. Conclusion

*[3 ou 4 phrases personnelles : ce que chacun a appris]*
