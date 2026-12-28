**0. Seulement si vous n'avez pas encore le dépôt sur votre PC**
```bash
git clone https://github.com/raphael-mttd/projet-pcoo-marooned.git
cd projet-pcoo-marooned
```

**1. Vérifier que votre travail est enregistré** (depuis la racine du dépôt)
```bash
git status
```
S'il y a des fichiers modifiés, commitez-les avant de continuer.

**2. Récupérer ma branche et aller dessus**
```bash
git fetch origin
git switch feat/nico-integration
git pull
```

**3. Lancer le jeu**
```bash
cd projet_pcoo
./gradlew lwjgl3:run
```
Sous Windows : `.\gradlew.bat lwjgl3:run`

**4. Lancer les tests (facultatif)**
```bash
./gradlew test
```

**5. Revenir sur votre branche**
```bash
cd ..
git restore projet_pcoo/assets/assets.txt
git switch -
```

Commandes du jeu : ZQSD ou les flèches pour bouger, E pour parler, ramasser, ouvrir et accepter, X pour refuser, Espace pour attaquer, F pour manger une noix de coco, Échap pour la pause, G pour l'aide aux touches.
À essayer : ramasser les noix de coco, parler à Barnaby en haut de l'escalier, lui échanger 3 noix de coco contre la clé et le coutelas, ouvrir la porte, prendre les portails à droite et en bas.
