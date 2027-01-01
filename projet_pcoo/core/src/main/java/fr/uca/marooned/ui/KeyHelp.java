package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;

/** Aide aux touches : une ligne discrète en bas à droite, et un panneau qu'on affiche ou cache. */
public class KeyHelp extends ScreenOverlay {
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

    private boolean open; // le panneau est affiché

    /** Affiche le panneau, ou le cache. */
    public void toggle() {
        open = !open;
    }

    public void render() {
        if (open) {
            drawPanel();
        }
        batch.begin();
        font.setColor(1, 1, 1, 0.6f); // discret
        font.draw(batch, open ? "G : cacher l'aide" : "G : aide aux touches", 0, 24, RIGHT, Align.right, false);
        batch.end();
    }

    private void drawPanel() {
        float height = KEYS.length * LINE + 2 * PADDING - 4;
        float left = RIGHT - WIDTH;
        drawShade(left, BOTTOM, WIDTH, height, 0.65f);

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
}
