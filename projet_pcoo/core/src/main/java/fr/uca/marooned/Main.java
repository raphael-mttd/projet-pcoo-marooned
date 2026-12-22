package fr.uca.marooned;

import com.badlogic.gdx.Game;
import fr.uca.marooned.view.GameScreen;

public class Main extends Game {
    @Override
    public void create() {
        setScreen(new GameScreen());
    }
}
