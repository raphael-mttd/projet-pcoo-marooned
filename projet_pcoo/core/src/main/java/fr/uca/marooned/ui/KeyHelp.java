package fr.uca.marooned.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;

/** Aide aux touches : une ligne discrète en bas à droite, et un panneau qu'on affiche ou cache. */
public class KeyHelp implements Disposable {
    /** Chaque touche et ce qu'elle fait. Le menu pause affiche la même liste. */
    static final String[][] KEYS = {
            {"ZQSD ou flèches", "se déplacer"},
            {"E", "parler, ramasser, ouvrir, accepter"},
            {"X", "refuser"},
            {"Espace", "attaquer"},
            {"F", "manger une noix de coco"},
            {"G", "afficher ou cacher l'aide"},
            {"Échap", "pause"},
    };

    private static final float RIGHT = 630; // bord droit de l'aide
    private static final float BOTTOM = 50; // bas du panneau, au-dessus de « E : ... »
    private static final float WIDTH = 370;
    private static final float LINE = 20; // hauteur d'une ligne
    private static final float PADDING = 10;
    private static final float KEY_WIDTH = 115; // largeur de la colonne des touches

    private final SpriteBatch batch = new SpriteBatch();
    private final ShapeRenderer shapes = new ShapeRenderer();
    private final BitmapFont font = new BitmapFont();
    // Repère fixe de 640 x 480, comme le HUD
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);
    private boolean open; // le panneau est affiché

    /** Affiche le panneau, ou le cache. */
    public void toggle() {
        open = !open;
    }

    public void render() {
        if (open) {
            drawPanel();
        }
        batch.setProjectionMatrix(screen);
        batch.begin();
        font.setColor(1, 1, 1, 0.6f); // discret
        font.draw(batch, open ? "G : cacher l'aide" : "G : aide aux touches", 0, 24, RIGHT, Align.right, false);
        batch.end();
    }

    private void drawPanel() {
        float height = KEYS.length * LINE + 2 * PADDING - 4;
        float left = RIGHT - WIDTH;
        Gdx.gl.glEnable(GL20.GL_BLEND); // sans ça, la transparence est ignorée
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, 0.65f);
        shapes.rect(left, BOTTOM, WIDTH, height);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(screen);
        batch.begin();
        float y = BOTTOM + height - PADDING;
        for (String[] key : KEYS) {
            font.setColor(Color.TAN);
            font.draw(batch, key[0], left + PADDING, y, KEY_WIDTH, Align.right, false);
            font.setColor(Color.WHITE);
            font.draw(batch, key[1], left + PADDING + KEY_WIDTH + 12, y);
            y -= LINE;
        }
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
