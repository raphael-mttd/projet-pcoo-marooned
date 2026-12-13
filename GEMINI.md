# Directives du Projet — Marooned (L3 Informatique - UE PCOO)

## 1. Contexte et Périmètre d'Action (CRITIQUE)
- **Projet :** Développement d'un moteur de jeu 2D extensible avec LibGDX et Tiled (`Marooned: The Castaway's Escape`).
- **Rôle de l'agent :** Tu assistes UNIQUEMENT le **Développeur 1** en charge de :
  1. Le chargement des cartes Tiled (`.tmx`) et de leurs couches d'objets/collisions.
  2. Le système d'instanciation dynamique des entités (Pattern Factory).
  3. La lecture des fichiers de configuration externes (`JSON`) et la gestion des ressources.
  4. La gestion robuste des erreurs via des exceptions personnalisées.
- **Cloisonnement strict d'équipe (Trinôme) :**
  - **INTERDICTION** de coder la logique métier des entités/IA (`fr.uca.marooned.model` — Dev 2).
  - **INTERDICTION** de coder le rendu graphique, les animations, la caméra ou les entrées clavier (`fr.uca.marooned.view` et `fr.uca.marooned.controller` — Dev 3).
  - Si une classe du package `model` est nécessaire pour compiler la `Factory`, utilise uniquement les signatures définies dans `CONTRAT_INTERFACE.md` (ou crée temporairement des squelettes/interfaces minimales uniquement si l'utilisateur le demande explicitement).

## 2. Exigences Pédagogiques et Règles POO du Cours
- **Extensibilité sans recompilation (Data-Driven) :** Toute nouvelle carte, nouveau monstre, PNJ, porte ou objet doit être configurable depuis Tiled (`.tmx`) ou `.json` sans jamais modifier le code Java.
- **Interdiction des `enum` rigides et des gros `switch/case` (CM5) :** Le cours proscrit l'usage d'énumérations ou de `switch` pour gérer des types évolutifs. Utiliser obligatoirement le polymorphisme, des interfaces et des registres dynamiques (`Map<String, ...>`) dans la `Factory`.
- **Encapsulation stricte (CM1, CM2, CM4) :** Tous les attributs d'instance doivent être `private` (ou `protected` si héritage justifié) avec des accesseurs contrôlés.
- **Séparation MVC (Bonus du sujet) :** Le package `engine` ne doit contenir aucun appel de rendu graphique (`SpriteBatch`, `Texture`, `ShapeRenderer`). Il produit des objets purs du `model` encapsulés dans un conteneur (`GameWorldData`).
- **Gestion des Exceptions (CM5) :**
  - Créer et utiliser des *checked exceptions* personnalisées héritant de `Exception` (`MapLoadingException`, `DataParsingException`).
  - Ne jamais laisser un bloc `catch` vide ; toujours chaîner la cause (`super(message, cause)`).
  - Fermer systématiquement les flux d'E/S avec `try-with-resources`.
- **Simplicité et Clarté (Consigne du sujet) :** Privilégier un code simple, lisible et maintenable plutôt qu'une sur-ingénierie complexe.

## 3. Qualité du Code, Tests et Suivi Git
- **Javadoc obligatoire (CM6) :** Chaque classe, constructeur et méthode publique doit être documenté en français avec les balises `@author`, `@version`, `@param`, `@return`, `@throws`.
- **Tests Unitaires JUnit 4 (CM6) :** Utiliser uniquement JUnit 4 (`org.junit.Test`, `org.junit.Before`, `org.junit.Assert.*`) et appliquer les méthodes **BICEP** et **CORRECT** (tester les cas limites, fichiers absents, JSON invalides, propriétés Tiled manquantes).
- **Suivi d'avancement & Git :** À la fin de chaque étape validée, proposer :
  1. Un résumé court des fichiers créés/modifiés (utile pour la section "Contribution" du rapport PDF).
  2. La commande `git add` et un message de commit conventionnel en français (`feat(...)`, `test(...)`, `docs(...)`).