package fr.uca.marooned.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Disposable;

/** Voile noir par-dessus tout l'écran, pour un fondu. */
public class ScreenFade implements Disposable {
    private final ShapeRenderer shapes = new ShapeRenderer();
    // Repère fixe de 640 x 480, comme le HUD
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, 640, 480);

    /** Dessine le voile : 0 = invisible, 1 = tout noir. */
    public void render(float opacity) {
        Gdx.gl.glEnable(GL20.GL_BLEND); // sans ça, la transparence est ignorée
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(screen);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        shapes.setColor(0, 0, 0, opacity);
        shapes.rect(0, 0, 640, 480);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
