# Marooned : projet Gradle

Le jeu, écrit en Java avec [LibGDX](https://libgdx.com/) et [Tiled](https://www.mapeditor.org/).
La présentation du projet, les touches et l'architecture sont dans le [README principal](../README.md).

## Les cartes

Elles sont dans `assets/maps/` et s'ouvrent avec Tiled.

| Carte | Contenu |
| :--- | :--- |
| `spawn.tmx` | Départ d'Edward, Barnaby et le bateau |
| `map_planche.tmx` | Crabe voleur, qui a la planche, et entrée de la grotte |
| `map_voile.tmx` | Squelettes embusqués, qui gardent la voile |
| `grotte.tmx` | Labyrinthe, énigme des dalles et capitaine squelette, qui a le compas |

Les calques et les propriétés à respecter sont dans [`CONTRAT_INTERFACE.md`](../CONTRAT_INTERFACE.md).

## Les modules

- `core` : tout le jeu, avec ses tests.
- `lwjgl3` : le lanceur pour ordinateur.

## Les commandes

À lancer depuis ce dossier. Sous Windows, remplacer `./gradlew` par `.\gradlew.bat`.

| Commande | Effet |
| :--- | :--- |
| `./gradlew lwjgl3:run` | Lance le jeu |
| `./gradlew test` | Lance les tests JUnit |
| `./gradlew lwjgl3:jar` | Crée `lwjgl3/build/libs/marooned-1.0.0.jar` |
| `java -jar lwjgl3/build/libs/marooned-1.0.0.jar` | Lance le jeu depuis le `.jar` |
| `./gradlew clean` | Supprime les fichiers compilés |
