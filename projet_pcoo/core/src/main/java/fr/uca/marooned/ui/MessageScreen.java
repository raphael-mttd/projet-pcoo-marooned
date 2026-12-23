package fr.uca.marooned.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;

/** Écran simple : un titre, un texte d'aide, et une action pour Entrée et Échap. */
public class MessageScreen extends ScreenAdapter {
    private static final float WIDTH = 640;
    private static final float HEIGHT = 480;

    private final String title;
    private final Color titleColor;
    private final String help;
    private final Runnable onEnter; // ce que fait la touche Entrée
    private final Runnable onEscape; // ce que fait la touche Échap

    private Viewport viewport;
    private SpriteBatch batch;
    private BitmapFont font;

    public MessageScreen(String title, Color titleColor, String help, Runnable onEnter, Runnable onEscape) {
        this.title = title;
        this.titleColor = titleColor;
        this.help = help;
        this.onEnter = onEnter;
        this.onEscape = onEscape;
    }

    /** Appelée par LibGDX quand l'écran s'affiche. */
    @Override
    public void show() {
        viewport = new FitViewport(WIDTH, HEIGHT);
        batch = new SpriteBatch();
        font = new BitmapFont();
        // Lisse la police, car on l'agrandit pour le titre
        font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear);
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.08f, 0.1f, 0.14f, 1);
        viewport.apply(true);
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        font.getData().setScale(2.5f);
        font.setColor(titleColor);
        font.draw(batch, title, 0, 320, WIDTH, Align.center, false);
        font.getData().setScale(1);
        font.setColor(Color.WHITE);
        font.draw(batch, help, 0, 200, WIDTH, Align.center, false);
        batch.end();

        // En dernier : ces actions peuvent changer d'écran, et donc libérer celui-ci
        if (Gdx.input.isKeyJustPressed(Keys.ENTER)) {
            onEnter.run();
        } else if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            onEscape.run();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    /** Appelée par LibGDX quand on passe à un autre écran. */
    @Override
    public void hide() {
        dispose();
    }

    @Override
    public void dispose() {
        if (batch != null) {
            batch.dispose();
            font.dispose();
            batch = null;
        }
    }
}
