package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

import java.util.ArrayList;
import java.util.List;

/** Fait passer des rafales de vent sur l'écran, dehors. */
public class WindRenderer implements Disposable {
    private static final float MIN_WAIT = 0.15f; // temps entre deux rafales, en secondes
    private static final float MAX_WAIT = 0.55f;
    private static final float MIN_LENGTH = 300; // longueur d'une rafale, en pixels
    private static final float MAX_LENGTH = 560;
    private static final float LOOP_CHANCE = 0.35f; // part des rafales qui font une boucle
    private static final float OPACITY = 0.65f; // de 0 (invisible) à 1

    private final ShapeRenderer shapes = new ShapeRenderer();
    private final List<Gust> gusts = new ArrayList<>();
    private float wait; // temps avant la prochaine rafale

    /** Fait avancer les rafales, et en lance une nouvelle de temps en temps. */
    public void update(OrthographicCamera camera, float delta) {
        gusts.forEach(gust -> gust.update(delta));
        gusts.removeIf(Gust::isOver);
        wait -= delta;
        if (wait <= 0) {
            wait = MathUtils.random(MIN_WAIT, MAX_WAIT);
            gusts.add(createGust(camera));
        }
    }

    public void render(OrthographicCamera camera) {
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapes.setProjectionMatrix(camera.combined);
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        gusts.forEach(this::draw);
        shapes.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    /** Oublie les rafales de la carte précédente. */
    public void clear() {
        gusts.clear();
    }

    /** Une rafale qui part d'un endroit au hasard, à l'écran ou juste à gauche. */
    private Gust createGust(OrthographicCamera camera) {
        float x = camera.position.x + camera.viewportWidth * MathUtils.random(-0.7f, 0.2f);
        float y = camera.position.y + camera.viewportHeight * MathUtils.random(-0.45f, 0.45f);
        return new Gust(x, y, MathUtils.random(MIN_LENGTH, MAX_LENGTH), MathUtils.randomBoolean(LOOP_CHANCE));
    }

    private void draw(Gust gust) {
        for (int i = 0; i < gust.getPath().size(); i++) {
            float strength = gust.getStrength(i);
            if (strength > 0) {
                Vector2 point = gust.getPath().get(i);
                float x = MathUtils.floor(point.x);
                float y = MathUtils.floor(point.y);
                shapes.setColor(1, 1, 1, OPACITY * strength);
                shapes.rect(x, y, 2, 1);
                shapes.setColor(1, 1, 1, OPACITY * strength * strength); // la traînée s'épaissit petit à petit
                shapes.rect(x, y + 1, 2, 1);
            }
        }
    }

    @Override
    public void dispose() {
        shapes.dispose();
    }
}
