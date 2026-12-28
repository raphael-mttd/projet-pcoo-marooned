package fr.uca.marooned.controller;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;

/** Le menu pause : retient le choix surligné, et celui que le joueur valide. Reçoit le clavier tant qu'il est ouvert. */
public class PauseController extends InputAdapter {

    /** Les choix du menu, de haut en bas. */
    public enum Choice {
        RESUME("Reprendre"),
        RESTART("Recommencer depuis le début"),
        QUIT("Quitter vers le menu");

        private final String label;

        Choice(String label) {
            this.label = label;
        }

        public String getLabel() {
            return label;
        }
    }

    private boolean open;
    private Choice selected = Choice.RESUME; // le choix surligné
    private Choice confirmed; // le choix validé, ou null

    /** Ouvre le menu sur « Reprendre ». */
    public void open() {
        open = true;
        selected = Choice.RESUME;
        confirmed = null;
    }

    public void close() {
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    public Choice getSelected() {
        return selected;
    }

    /** Le choix validé, donné une seule fois, ou null. */
    public Choice consumeChoice() {
        Choice choice = confirmed;
        confirmed = null;
        return choice;
    }

    @Override
    public boolean keyDown(int keycode) {
        switch (keycode) {
            case Keys.UP, Keys.W -> move(-1); // W est la touche Z d'un clavier français
            case Keys.DOWN, Keys.S -> move(1);
            case Keys.ENTER -> confirmed = selected;
            case Keys.ESCAPE -> confirmed = Choice.RESUME;
            default -> {
                return false;
            }
        }
        return true;
    }

    /** Monte ou descend d'un choix, et revient de l'autre côté au bout de la liste. */
    private void move(int step) {
        Choice[] choices = Choice.values();
        selected = choices[(selected.ordinal() + step + choices.length) % choices.length];
    }
}
