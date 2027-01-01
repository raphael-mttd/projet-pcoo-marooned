package fr.uca.marooned.controller;

import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PressurePlate;
import fr.uca.marooned.model.PuzzleGate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** L'énigme des dalles : Edward marche dessus dans le bon ordre pour ouvrir la grille. Une seule énigme par carte. */
public class PuzzleController {
    private static final float ERROR = 0.6f; // durée d'affichage d'une erreur, en secondes
    private static final float FEET = 4; // hauteur des pieds d'Edward dans sa boîte, en pixels

    /** L'éclairage d'une dalle. */
    public enum Light { OFF, ON, WRONG, SOLVED }

    private final List<PressurePlate> plates = new ArrayList<>(); // dans l'ordre de la solution
    private PuzzleGate gate; // la grille à ouvrir, ou null s'il n'y a pas d'énigme
    private PuzzleGate openedGate; // la grille qui vient de s'ouvrir, ou null
    private PressurePlate pressed; // la dalle sous les pieds d'Edward, ou null
    private int progress; // nombre de dalles déjà trouvées
    private float errorTime; // temps d'affichage restant de l'erreur

    /** À appeler à chaque changement de carte. Une énigme déjà résolue le reste, une énigme commencée repart à zéro. */
    public void enterMap(List<Entity> entities) {
        plates.clear();
        gate = null;
        openedGate = null;
        pressed = null;
        progress = 0;
        errorTime = 0;
        for (Entity entity : entities) {
            if (entity instanceof PressurePlate plate) {
                plates.add(plate);
            } else if (entity instanceof PuzzleGate found) {
                gate = found;
            }
        }
        plates.sort(Comparator.comparingInt(PressurePlate::getOrder));
        checkPuzzle();
    }

    /** Appelée à chaque image. Une dalle ne compte qu'au moment où Edward pose le pied dessus. */
    public void update(Player player, float delta) {
        errorTime = Math.max(0, errorTime - delta);
        PressurePlate underfoot = findPlateUnder(player);
        if (underfoot != pressed) {
            pressed = underfoot;
            if (underfoot != null) {
                press(underfoot);
            }
        }
    }

    public Light getLight(PressurePlate plate) {
        if (gate.isOpen()) {
            return Light.SOLVED;
        }
        if (plate.getOrder() <= progress) {
            return Light.ON;
        }
        return errorTime > 0 ? Light.WRONG : Light.OFF;
    }

    /** La grille qui vient de s'ouvrir, ou null. Donnée une seule fois, pour libérer le passage. */
    public PuzzleGate consumeOpenedGate() {
        PuzzleGate opened = openedGate;
        openedGate = null;
        return opened;
    }

    private void press(PressurePlate plate) {
        if (gate.isOpen() || plate.getOrder() <= progress) {
            return; // déjà allumée : repasser dessus ne coûte rien
        }
        if (plate.getOrder() == progress + 1) {
            progress++;
            if (progress == plates.size()) {
                gate.open();
                openedGate = gate;
            }
        } else {
            progress = 0;
            errorTime = ERROR;
        }
    }

    private PressurePlate findPlateUnder(Player player) {
        float x = player.getX() + player.getWidth() / 2;
        float y = player.getY() + FEET;
        for (PressurePlate plate : plates) {
            if (x >= plate.getX() && x < plate.getX() + plate.getWidth()
                    && y >= plate.getY() && y < plate.getY() + plate.getHeight()) {
                return plate;
            }
        }
        return null;
    }

    /** Une erreur dans Tiled rendrait l'énigme impossible : on la signale dès l'entrée sur la carte. */
    private void checkPuzzle() {
        if (plates.isEmpty() != (gate == null)) {
            throw new IllegalStateException("Une énigme demande des PressurePlate et une PuzzleGate sur la même carte");
        }
        for (int i = 0; i < plates.size(); i++) {
            if (plates.get(i).getOrder() != i + 1) {
                throw new IllegalStateException("Les dalles doivent être numérotées 1, 2, 3... (propriété order)");
            }
        }
    }
}
