package fr.uca.marooned.ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import fr.uca.marooned.controller.GameState;
import fr.uca.marooned.view.GameScreen;

import java.util.Map;

/** Seul endroit qui décide quel écran afficher. Garde aussi la partie enregistrée au dernier feu de camp. */
public class ScreenManager {
    private final Game game;
    private GameState checkpoint; // null tant qu'Edward ne s'est pas reposé à un feu

    public ScreenManager(Game game) {
        this.game = game;
    }

    public void showMenu() {
        game.setScreen(new MessageScreen("Marooned", Color.GOLD,
                "Entrée : jouer\n\nÉchap : quitter",
                Map.of(Keys.ENTER, this::startGame, Keys.ESCAPE, Gdx.app::exit)));
    }

    /** Nouvelle partie : un GameScreen neuf, donc vie et inventaire remis à zéro. */
    public void startGame() {
        checkpoint = null;
        game.setScreen(new GameScreen(this, null));
    }

    /** Retient la partie, telle qu'elle est au feu de camp. */
    public void saveCheckpoint(GameState state) {
        checkpoint = state;
    }

    /** Un GameScreen neuf, remis dans l'état du dernier feu de camp. */
    private void respawn() {
        game.setScreen(new GameScreen(this, checkpoint));
    }

    /** On ne peut réapparaître que si un feu de camp a déjà servi. */
    public void showGameOver() {
        if (checkpoint == null) {
            game.setScreen(new MessageScreen("Game over", Color.FIREBRICK,
                    "Entrée : recommencer\n\nÉchap : quitter vers le menu",
                    Map.of(Keys.ENTER, this::startGame, Keys.ESCAPE, this::showMenu)));
        } else {
            game.setScreen(new MessageScreen("Game over", Color.FIREBRICK,
                    "Entrée : réapparaître au feu de camp\n\nR : recommencer depuis le début"
                            + "\n\nÉchap : quitter vers le menu",
                    Map.of(Keys.ENTER, this::respawn, Keys.R, this::startGame, Keys.ESCAPE, this::showMenu)));
        }
    }

    public void showVictory() {
        game.setScreen(new MessageScreen("Victoire !", Color.LIME,
                "Vous prenez le large.\n\nEntrée : rejouer\n\nÉchap : menu",
                Map.of(Keys.ENTER, this::startGame, Keys.ESCAPE, this::showMenu)));
    }
}
