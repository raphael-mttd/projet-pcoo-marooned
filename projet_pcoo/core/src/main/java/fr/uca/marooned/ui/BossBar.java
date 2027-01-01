package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.model.Monster;
import java.util.Map;

/** Nom et barre de vie du boss, en haut de l'écran, sous la vie d'Edward. */
public class BossBar implements Disposable {
    private static final Map<String, String> NAMES = Map.of("skeleton_captain", "Capitaine squelette");
    private static final float WIDTH = 300;
    private static final float HEIGHT = 10;
    private static final float X = (640 - WIDTH) / 2; // centrée
    private static final float Y = 425;
    private static final float BORDER = 2;

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    // Repère fixe de 640 x 480, comme le HUD
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    public void render(Monster boss) {
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(Color.BLACK);
        shapes.rect(X - BORDER, Y - BORDER, WIDTH + 2 * BORDER, HEIGHT + 2 * BORDER);
        shapes.setColor(Color.FIREBRICK);
        shapes.rect(X, Y, WIDTH * boss.getHp() / boss.getMaxHp(), HEIGHT);
        shapes.end();

        String name = NAMES.getOrDefault(boss.getMonsterType(), boss.getMonsterType());
        batch.setProjectionMatrix(screen);
        batch.begin();
        font.setColor(Color.BLACK); // ombre, pour rester lisible
        font.draw(batch, name, X + 1, Y - 7, WIDTH, Align.center, false);
        font.setColor(Color.WHITE);
        font.draw(batch, name, X, Y - 6, WIDTH, Align.center, false);
        batch.end();
    }

    @Override
    public void dispose() {
        shapes.dispose();
        batch.dispose();
        font.dispose();
    }
}
