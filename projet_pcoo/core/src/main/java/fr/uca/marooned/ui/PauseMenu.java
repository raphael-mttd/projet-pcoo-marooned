package fr.uca.marooned.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.utils.Align;
import fr.uca.marooned.controller.PauseController.Choice;

/** Dessine le menu pause : les choix, puis le rappel des touches. */
public class PauseMenu extends ScreenOverlay {
    private static final float LINE = 24; // hauteur d'une ligne

    public PauseMenu() {
        // Lisse la police, car on l'agrandit pour le titre
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    /** Dessine le menu, avec ce choix surligné. */
    public void render(Choice selected) {
        batch.begin();
        font.getData().setScale(2);
        font.setColor(Color.GOLD);
        font.draw(batch, "Pause", 0, 400, SCREEN_WIDTH, Align.center, false);
        font.getData().setScale(1);

        float y = 335;
        for (Choice choice : Choice.values()) {
            boolean active = choice == selected;
            font.setColor(active ? Color.YELLOW : Color.LIGHT_GRAY);
            font.draw(batch, active ? "> " + choice.getLabel() + " <" : choice.getLabel(),
                    0, y, SCREEN_WIDTH, Align.center, false);
            y -= LINE;
        }

        y = 230;
        for (String[] key : KeyHelp.KEYS) {
            font.setColor(Color.TAN);
            font.draw(batch, key[0], 0, y, SCREEN_WIDTH / 2 - 50, Align.right, false);
            font.setColor(Color.WHITE);
            font.draw(batch, key[1], SCREEN_WIDTH / 2 - 30, y);
            y -= LINE;
        }
        font.setColor(Color.LIGHT_GRAY);
        font.draw(batch, "Haut / Bas : choisir      Entrée : valider", 0, 50, SCREEN_WIDTH, Align.center, false);
        batch.end();
    }
}
