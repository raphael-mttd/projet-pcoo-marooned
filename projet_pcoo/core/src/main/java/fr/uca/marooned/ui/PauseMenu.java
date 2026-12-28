package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.controller.PauseController.Choice;

/** Dessine le menu pause : les choix, puis le rappel des touches. */
public class PauseMenu implements Disposable {
    private static final float WIDTH = 640;
    private static final float LINE = 24; // hauteur d'une ligne

    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont();
    // Repère fixe de 640 x 480, comme le HUD
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    public PauseMenu() {
        // Lisse la police, car on l'agrandit pour le titre
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    /** Dessine le menu, avec ce choix surligné. */
    public void render(Choice selected) {
        batch.setProjectionMatrix(screen);
        batch.begin();
        font.getData().setScale(2);
        font.setColor(Color.GOLD);
        font.draw(batch, "Pause", 0, 400, WIDTH, Align.center, false);
        font.getData().setScale(1);

        float y = 335;
        for (Choice choice : Choice.values()) {
            boolean active = choice == selected;
            font.setColor(active ? Color.YELLOW : Color.LIGHT_GRAY);
            font.draw(batch, active ? "> " + choice.getLabel() + " <" : choice.getLabel(),
                    0, y, WIDTH, Align.center, false);
            y -= LINE;
        }

        y = 230;
        for (String[] key : KeyHelp.KEYS) {
            font.setColor(Color.TAN);
            font.draw(batch, key[0], 0, y, WIDTH / 2 - 50, Align.right, false);
            font.setColor(Color.WHITE);
            font.draw(batch, key[1], WIDTH / 2 - 30, y);
            y -= LINE;
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Haut / Bas : choisir      Entrée : valider", 0, 50, WIDTH, Align.center, false);
        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
