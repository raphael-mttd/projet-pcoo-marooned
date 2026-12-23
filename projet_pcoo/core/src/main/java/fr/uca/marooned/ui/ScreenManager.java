package fr.uca.marooned.ui;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import fr.uca.marooned.view.GameScreen;

/** Seul endroit qui décide quel écran afficher. */
public class ScreenManager {
    private final Game game;

    public ScreenManager(Game game) {
        this.game = game;
    }

    public void showMenu() {
        game.setScreen(new MessageScreen("Marooned", Color.GOLD,
                "Entrée : jouer\n\nÉchap : quitter",
                this::startGame, Gdx.app::exit));
    }

    /** Nouvelle partie : un GameScreen neuf, donc vie et inventaire remis à zéro. */
    public void startGame() {
        game.setScreen(new GameScreen(this));
    }

    public void showGameOver() {
        game.setScreen(new MessageScreen("Game over", Color.FIREBRICK,
                "Entrée : recommencer\n\nÉchap : menu",
                this::startGame, this::showMenu));
    }

    public void showVictory() {
        game.setScreen(new MessageScreen("Victoire !", Color.LIME,
                "Vous prenez le large.\n\nEntrée : rejouer\n\nÉchap : menu",
                this::startGame, this::showMenu));
    }
}
