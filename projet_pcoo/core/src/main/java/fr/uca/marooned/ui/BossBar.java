package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Align;
import fr.uca.marooned.model.Monster;
import java.util.Map;

/** Nom et barre de vie du boss, en haut de l'écran, sous la vie d'Edward. */
public class BossBar extends ScreenOverlay {
    private static final Map<String, String> NAMES = Map.of("skeleton_captain", "Capitaine squelette");
    private static final float WIDTH = 300;
    private static final float HEIGHT = 10;
    private static final float X = (SCREEN_WIDTH - WIDTH) / 2; // centrée
    private static final float Y = 425;
    private static final float BORDER = 2;

    public void render(Monster boss) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.BLACK);
        shapes.rect(X - BORDER, Y - BORDER, WIDTH + 2 * BORDER, HEIGHT + 2 * BORDER);
        shapes.setColor(Color.FIREBRICK);
        shapes.rect(X, Y, WIDTH * boss.getHp() / boss.getMaxHp(), HEIGHT);
        shapes.end();

        String name = NAMES.getOrDefault(boss.getMonsterType(), boss.getMonsterType());
        batch.begin();
        font.setColor(Color.BLACK); // ombre, pour rester lisible
        font.draw(batch, name, X + 1, Y - 7, WIDTH, Align.center, false);
        font.setColor(Color.WHITE);
        font.draw(batch, name, X, Y - 6, WIDTH, Align.center, false);
        batch.end();
    }
}
