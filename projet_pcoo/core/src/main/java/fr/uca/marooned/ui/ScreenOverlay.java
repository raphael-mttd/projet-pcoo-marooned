package fr.uca.marooned.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** Ce qui se dessine par-dessus le jeu : des outils de dessin, dans un repère fixe qui ne suit pas la caméra. */
public abstract class ScreenOverlay implements Disposable {
    protected static final float SCREEN_WIDTH = 640;
    protected static final float SCREEN_HEIGHT = 480;

    protected final SpriteBatch batch = new SpriteBatch(); // dessine les images et le texte
    protected final ShapeRenderer shapes = new ShapeRenderer(); // dessine les formes
    protected final BitmapFont font = new BitmapFont(); // police intégrée de LibGDX

    protected ScreenOverlay() {
        Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);
        batch.setProjectionMatrix(screen);
        shapes.setProjectionMatrix(screen);
    }

    /** Dessine un rectangle noir transparent : 0 = invisible, 1 = tout noir. */
    protected void drawShade(float x, float y, float width, float height, float opacity) {
        Gdx.gl.glEnable(GL20.GL_BLEND); // sans ça, la transparence est ignorée
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, opacity);
        shapes.rect(x, y, width, height);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Libère la mémoire graphique, appelée par GameScreen. */
    @Override
    public void dispose() {
        batch.dispose();
        shapes.dispose();
        font.dispose();
    }
}
