Voici un scénario calibré pour votre projet de L3, conçu pour être captivant tout en restant techniquement simple à implémenter et en exploitant à 100 % Tiled et les fichiers JSON. 

 

Titre du projet : Marooned: The Castaway's Escape 

Synopsis & Contexte 

À la suite d’une mutinerie avortée, Edward, un quartier-maître trahi par son capitaine, est débarqué de force sur l’Île du Crâne, une terre hostile et réputée maudite. Laissé sans vivres ni armes, son seul espoir de survie et d'évasion repose sur une légende locale : un ancien navire marchand s'est échoué sur la crique nord de l'île. Pour le remettre à flot et fuir, Edward doit explorer les quatre régions de l'île, surmonter des épreuves et récupérer trois composants essentiels : du bois de cœur (mât), de la toile ignifugée (voile) et un gouvernail antique. 

 

Découpage du Scénario par Zones (Niveaux / Cartes Tiled) 

Chaque zone correspond à une carte Tiled distincte (.tmx), reliée aux autres par des déclencheurs de téléportation (Portal). 

 

Zone 1 : La Plage des Naufragés (Tutoriel & Début) 

    Ambiance : Sable fin, épaves échouées, crabes agressifs. 

 

    Situation initiale : Edward se réveille désarmé. 

 

    PNJ présent : Barnaby, un vieux marin ermite lui aussi abandonné des années plus tôt. 

 

    Énigme / Mission : Barnaby accepte de donner à Edward un vieux coutelas et une clé en os si Edward lui rapporte 3 noix de coco dispersées sur la plage. 

 

    Porte / Checkpoint : Une grande porte en bois verrouillée bloque l'accès à la jungle intérieure. Elle ne s'ouvre que si Edward possède la clé en os dans son inventaire. 

 

Zone 2 : La Jungle Humide & La Forêt Oubliée 

    Ambiance : Végétation dense, lianes, singes voleurs et serpents venimeux. 

 

    Épreuve / Mission : Naviguer à travers un labyrinthe de feuillages. Edward doit vaincre le "Gardien de la canopée" (un monstre patrouilleur plus coriace) qui garde le Bois de cœur. 

 

    Énigme des dalles : Pour traverser la rivière boueuse menant à la grotte, le joueur doit marcher sur 3 interrupteurs cachés dans un ordre précis afin de faire apparaître un pont de bois. 

 

    Checkpoint : L'activation des 3 dalles déclenche l'ouverture de l'entrée vers les cavernes. 

 

Zone 3 : Les Grottes Cristallines & Le Passage du Volcan 

    Ambiance : Roches sombres, coulées de lave (obstacles qui infligent des dégâts), chauves-souris. 

 

    PNJ présent : L'Esprit de la roche (une statue votive interactive). 

 

    Énigme des torches : La caverne est plongée dans l'obscurité. Edward doit allumer 4 braseros en interagissant avec eux dans la bonne séquence pour dissiper la barrière magique. 

 

    Récompense : En résolvant l'énigme et en contournant les pièges de lave, Edward récupère la Toile ignifugée et le Gouvernail antique. 

 

Zone 4 : La Crique Secrète (Final) 

    Ambiance : Crique isolée où repose l'épave réparable. 

 

    Épreuve finale : Le capitaine félon a laissé sur place deux de ses hommes pour surveiller la plage. Edward doit soit les éliminer, soit les contourner grâce au décor. 

 

    Condition de victoire : Atteindre l'épave avec les 3 objets clés dans l'inventaire. L'interaction avec le navire déclenche la cinématique/écran de fin ("Victoire : Vous prenez le large"). 

 

Traduction Technique dans Tiled & JSON (Zéro code Java modifié pour changer le jeu !) 

Pour garantir le respect absolu de la consigne (enrichir le jeu sans recompiler), voici comment votre scénario est configuré : 

 

1. Configuration des Objets et Portails dans Tiled (.tmx) 

    Changement de zone : 

 

    Rectangle Tiled type: "Portal" 

 

    Propriétés personnalisées : targetMap: "grotte.tmx", targetX: 32, targetY: 64. 

 

    Portes verrouillées / Checkpoints : 

 

    Objet Tiled type: "Door" 

 

    Propriétés personnalisées : requiredItem: "bone_key", targetDoorId: "jungle_gate". 

 

    Monstres & Obstacles : 

 

    Objet Tiled type: "Monster" 

 

    Propriétés personnalisées : monsterId: "snake", hp: 30, speed: 80, strategy: "Patrol". 

 

    Dalles / Interrupteurs : 

 

    Objet Tiled type: "Trigger" 

 

    Propriétés personnalisées : triggerId: "switch_1", targetAction: "open_bridge". 

 

2. Données externes en JSON (assets/data/) 

    dialogues.json : Stocke les textes des PNJ et les conditions de quête. 

 

JSON 

{ 
  "barnaby": { 
    "initial": "Trouve-moi 3 noix de coco si tu veux ma clé...", 
    "quest_completed": "Tiens, prends cette clé. La jungle t'attend !" 
  } 
} 
 

    items.json : Définit les stats des objets ramassables. 

 

JSON 

{ 
  "bone_key": { "name": "Clé en os", "type": "KEY" }, 
  "cutlass": { "name": "Vieux coutelas", "type": "WEAPON", "damage": 15 }, 
  "ship_mast": { "name": "Bois de cœur", "type": "QUEST_ITEM" } 
} 
 

Répartition Concrète pour votre Trinôme sur ce Scénario 

    Développeur 1 (Moteur Tiled & Chargement de Données) : 

 

    Code le parser de couches d'objets Tiled : instancie les portes, portails, PNJ et coffres. 

 

    Développe le lecteur de fichiers items.json et dialogues.json avec gestion propre des exceptions (FileNotFoundException, JSONParseException).  

 

    Développeur 2 (Gameplay, Entités & Stratégies IA) : 

 

    Crée la hiérarchie Entity $\rightarrow$ Player, Monster, NPC.  

 

    Implémente le système d'inventaire (vérification si le joueur a la clé pour ouvrir une porte) et les quêtes. 

 

    Développe les patterns Strategy pour les monstres (ex. PatrolStrategy pour les crabes, AggressiveStrategy pour le gardien).  

 

    Développeur 3 (Rendu LibGDX, Collisions & Contrôleur) : 

 

    Met en place la caméra suivant Edward, le rendu des cartes de tuiles et les animations de sprites. 

 

    Gère les collisions (Edward contre les rochers/lave et contre les monstres). 

 

    Intègre la boîte de dialogue à l'écran lorsque le joueur appuie sur une touche d'action face à Barnaby ou une statue. 

 

Cette structure offre un jeu complet, visuellement gratifiant, avec un début, un milieu et une fin, tout en restant parfaitement réalisable dans le temps imparti. 

 

 

REPARTITION SUGGEREE DU TRAVAIL 

 

Pour respecter les exigences strictes du sujet (chaque membre doit avoir un rôle de développeur Java identifiable et justifiable dans le rapport, sans membres cantonnés aux assets ou au design), voici une proposition de découpage équilibré en 3 modules techniques clairs. 

 

Développeur 1 : Moteur de Cartes Tiled, Entrées/Sorties & Fabriques (Données & Parsing) 

Intitulé pour le rapport : Développeur du moteur de carte Tiled, gestion des données et parsing 

 

    Responsabilités & Code Java : 

 

    Intégration Tiled (TmxMapLoader) : Chargement des cartes .tmx, extraction des couches de tuiles (Tile Layers) pour les collisions de décor et des couches d'objets (Object Layers). 

 

    Pattern Factory : Création d'une EntityFactory qui lit les propriétés personnalisées d'un objet Tiled (type, hp, strategy, requiredItem, targetMap) et instancie dynamiquement l'objet métier correspondant sans instanciation codée en dur. 

 

    Système de Téléportation & Portails : Gestion du passage d'une carte à une autre lorsque le joueur pénètre dans un rectangle objet de type Portal. 

 

    Manipulation JSON & Gestion des Fichiers (CM5) : Développement d'un parseur JSON (avec l'utilitaire com.badlogic.gdx.utils.JsonReader ou org.json) pour charger items.json et dialogues.json.  

 

    Gestion des Exceptions (CM5) : Définition et propagation d'exceptions personnalisées (ex. MapLoadingException, InvalidMapPropertyException) avec gestion rigoureuse des erreurs d'I/O.  

 

Développeur 2 : Modèle Métier, Entités & Logique de Gameplay (Logique Pure) 

Intitulé pour le rapport : Développeur du gameplay, de la logique métier et des intelligences artificielles 

 

    Responsabilités & Code Java : 

 

    Architecture POO des Entités (CM2, CM3) : Création de la classe abstraite Entity, des interfaces de comportement (Movable, Interactable, Damageable) et des classes dérivées (Player, Monster, NPC, Door, Chest).  

 

    Pattern Strategy pour les IAs (CM5) : Implémentation d'une interface MoveStrategy (ou AIStrategy) avec ses concrétions (PatrolStrategy, ChaseStrategy, StationaryStrategy) pour éviter les longs blocs switch/case.  

 

    Système d'Inventaire & Quêtes : Gestion du sac du joueur, vérification des objets requis pour ouvrir les portes (ex. clé en os) ou réparer le navire (bois de cœur, voile, gouvernail), à l'aide des collections Java (ArrayList, HashMap).  

 

    Tests Unitaires JUnit 4 (CM6) : Écriture des suites de tests unitaires sur le modèle isolé (calcul des dégâts, ajout/retrait d'items, conditions de victoire).  

 

Développeur 3 : Vues LibGDX, Collisions & Contrôleur (Moteur Graphique & Physique) 

Intitulé pour le rapport : Développeur du moteur graphique LibGDX, de la physique et des contrôleurs 

 

    Responsabilités & Code Java : 

 

    Moteur de Collisions : Gestion des boîtes englobantes (Bounding Boxes / Hitboxes AABB) pour les collisions joueur/décor (tuiles bloquantes) et joueur/entités (ramassage d'objets, déclenchement d'événements, zones de dégâts comme la lave). 

 

    Contrôleur (Input) : Implémentation du pattern Contrôleur via l'InputProcessor de LibGDX (capture du clavier/souris pour les déplacements dans les 4 directions et la touche d'action "Interagir/Attaquer"). 

 

    Vue & Caméra LibGDX : Gestion de l'OrthographicCamera centrée sur le joueur, rendu du monde via OrthogonalTiledMapRenderer et affichage des animations de sprites (Animation<TextureRegion>). 

 

    Interface Utilisateur (HUD) & Menus : Rendu de la barre de vie, affichage de l'inventaire rapide, boîte de dialogue à l'écran quand on parle à un PNJ, et gestion des écrans (ScreenManager, menu principal, écran de Game Over/Victoire). 

 

Tableau Récapitulatif pour la Section 3 du Rapport 

Développeur 
	

Rôle Principal 
	

Modules Java Pris en Charge 
	

Concepts POO & Cours Clés 

Étudiant 1 
	

Moteur de Carte & I/O 
	

map, loader, factory, data 
	

Exceptions personnalisées, Lecture JSON, Design Pattern Factory  

 

Étudiant 2 
	

Modèle & Gameplay 
	

model.entity, model.strategy, model.inventory 
	

Classes abstraites, Interfaces, Pattern Strategy, JUnit 4  

 

Étudiant 3 
	

Vue, Contrôleur & Physique 
	

view, controller, physics, ui 
	

Séparation MVC, Bounding Boxes, Événements d'entrée, Caméra LibGDX 

Protocole de Travail Recommandé pour Éviter les Conflits Git 

    Définir les contrats d'abord (Jour 1-2) : 

 

    Accordez-vous sur les interfaces communes dans le modèle (par exemple, la méthode update(float delta), les getters getX(), getY(), getBounds()).  

 

    Tant que ces signatures de méthodes ne changent pas, chacun peut travailler dans son propre package sans bloquer les autres. 

 

    Arborescence par packages : 

 

    fr.uca.marooned.model (Étudiant 2) 

 

    fr.uca.marooned.engine.tiled et fr.uca.marooned.engine.io (Étudiant 1) 

 

    fr.uca.marooned.view et fr.uca.marooned.controller (Étudiant 3) 

 

    Branches Git : 

 

    Utilisez une branche develop et une branche par fonctionnalité (feat/tiled-loader, feat/player-inventory, feat/collision-system) pour alimenter le dépôt demandé par le sujet. 

 

Souhaitez-vous que l'on formalise ensemble la structure exacte des packages Java et les signatures des premières interfaces ?
