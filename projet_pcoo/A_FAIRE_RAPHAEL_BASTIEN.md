# Marooned : à faire et nouveautés (28/12/2026)

Tout est sur la branche `feat/nico-integration`. Pour l'essayer, suivez `POUR_TESTER_LE_JEU.md`.

## Raphaël

1. **Prioritaire : les dialogues de Barnaby** (`assets/data/dialogues.json`)

   Barnaby échange maintenant 3 noix de coco contre la clé et le coutelas. La clé n'est plus sur la plage, donc l'échange est le seul moyen d'ouvrir la porte, mais aucun dialogue ne le dit.
   - `quest_briefing`, 2e réplique : elle envoie chercher le coutelas sur la plage. Proposition :
     > « Prends garde aux crabes géants et aux squelettes. Rapporte-moi 3 noix de coco, et je te donnerai mon coutelas et ma clé en os ! »
   - `quest_reminder`, 2e réplique : elle envoie chercher la clé près de la crique. Proposition, valable aussi après l'échange :
     > « Si tu n'as pas encore ma clé en os, apporte-moi 3 noix de coco. »
   - Pas besoin de dialogue pour la récompense : le jeu pose déjà la question et l'annonce.

2. **Deux tests échouent sous Linux** : il faut enlever le `/` au début du chemin. Aucun effet sur le jeu.
   - `TiledMapParserTest`, ligne 301 : `"/assets\\maps\\island.tmx"`
   - `JsonDataLoaderTest`, ligne 356 : `"/assets\\data\\cp-items.json"`

## Bastien

1. **Relire ce que j'ai ajouté dans ta partie**
   - `model/Boat.java` : le bateau de la fin.
   - `model/Campfire.java` : le feu de camp, qui rend toute la vie.
   - `model/GuardedItem.java` : un objet qui n'apparaît qu'une fois ses gardiens vaincus. Il hérite de ton `WorldItem`, sans le modifier.
   - `model/PressurePlate.java` et `model/PuzzleGate.java` : les dalles de l'énigme et la grille qu'elles ouvrent.
   - `model/Sign.java` : un panneau à lire.
   - `controller/SpawnPatrolStrategy.java` : la patrouille des crabes. Elle utilise ta `PatrolMoveStrategy` sans la modifier.

2. **À garder**, car mon code s'en sert : `NPC.isQuestCompleted()`, `COCONUT_ITEM_ID` et `BARNABY_REQUIRED_COCONUTS`.

`ChaseMoveStrategy` est déjà branchée sur les squelettes, tu n'as rien à faire.

## À décider à trois

- **Les cartes finales** : combien, lesquelles, et qui dessine laquelle. Les trois cartes actuelles sont des cartes de test.
- **Où placer** les 3 pièces du bateau, les feux de camp et les monstres.
- **Ma proposition, à valider** : trois pièces du bateau, de plus en plus difficiles à obtenir.

  | Pièce (à choisir) | Comment on l'obtient | État |
  |---|---|---|
  | 1. La voile | Visible dès le début, mais derrière une porte fermée : il faut la clé de Barnaby | Codé, à placer sur la carte |
  | 2. La planche | Cachée, elle apparaît quand les squelettes en embuscade sont vaincus, avec le coutelas de Barnaby | Codé, à placer sur la carte |
  | 3. Le compas | Dans la grotte : un petit labyrinthe, des dalles à activer dans le bon ordre, puis un mini-boss | Codé, reste la carte |

  - Dans la grotte : des couloirs d'au moins 3 tuiles, l'indice pour l'ordre des dalles caché dans le labyrinthe, et un feu de camp entre les dalles et le mini-boss.
  - Les squelettes foncent tout droit sans contourner les murs, donc ils se bloqueraient dans le labyrinthe. On peut les mettre dans de petites salles, ou créer un autre monstre pour les couloirs (à voir).
  - Par rapport à `projet_pcoo.md`, il n'y a plus de jungle, et son gardien devient le mini-boss de la grotte.
- **Quand fusionner** `feat/nico-integration` dans `develop`.

## Les nouveautés

**Combat**
- Attaque avec Espace : coup de poing au début, puis coutelas après l'échange.
- Le monstre touché devient rouge et recule, et les dégâts s'affichent.
- Les squelettes poursuivent Edward. Ils ont 60 PV, et le poing ne leur fait aucun dégât.
- Les crabes font demi-tour aux murs, et un deuxième crabe longe la plage.

**Objets**
- L'échange avec Barnaby s'accepte (E) ou se refuse (X).
- F mange une noix de coco et rend 25 PV.
- Les pièces du bateau sont à part dans l'inventaire, avec un effet doré quand on en trouve une.

**Mort et sauvegarde**
- Se reposer à un feu de camp enregistre la partie (patron Memento). Après une mort, on y réapparaît dans le même état.
- Le game over propose de réapparaître, de recommencer ou de quitter.
- Fondu au noir à la mort, au départ et à la réapparition.

**Interface**
- Menu pause avec Échap, aide aux touches avec G.

## À utiliser dans Tiled

| Pour ajouter | Type | À régler |
|---|---|---|
| Un feu de camp | `Campfire` | rien, taille 24x16 |
| Un crabe qui va de gauche à droite | `Monster` | `strategy` = `patrol`, taille 24x16 |
| Un crabe qui va de haut en bas | `Monster` | `strategy` = `patrol_vertical`, taille 16x24 |
| Un squelette qui poursuit | `Monster` | `strategy` = `chase`, `aggroRadius` = distance de détection, `requiredWeaponId` = `cutlass` |
| Un squelette caché, qui sort du sol | `Monster` | `strategy` = `ambush`, `aggroRadius` = distance à laquelle il sort (100 par exemple), `requiredWeaponId` = `cutlass` |
| Le mini-boss | `Monster` | `monsterType` = `skeleton_captain`, `strategy` = `boss`, `aggroRadius` = distance à laquelle il se réveille, `requiredWeaponId` = `cutlass`, taille 30x40 |
| Un objet caché tant que ses gardiens sont en vie | `GuardedItem` | `itemId` = l'objet, `guards` = les ID Tiled des monstres, séparés par des virgules (`53` ou `53, 54`) |
| Une dalle d'énigme | `PressurePlate` | `symbol` = `sun`, `moon`, `star` ou `wave`, `order` = sa place dans la solution (1, 2, 3...), taille 32x32 |
| La grille ouverte par les dalles | `PuzzleGate` | rien, une seule énigme par carte |
| Un panneau à lire | `Sign` | `text` = le texte affiché, taille 24x16 |
| Un monstre qui ne craint qu'une arme | `Monster` | `requiredWeaponId` = l'arme (sans elle, tout le blesse) |

Le plus simple est de copier un monstre déjà placé sur une carte de test, puis de changer ses valeurs.
