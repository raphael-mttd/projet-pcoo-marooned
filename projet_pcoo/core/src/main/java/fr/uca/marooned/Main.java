package fr.uca.marooned;

import com.badlogic.gdx.Game;
import fr.uca.marooned.ui.ScreenManager;

public class Main extends Game {
    @Override
    public void create() {
        new ScreenManager(this).showMenu();
    }
}
