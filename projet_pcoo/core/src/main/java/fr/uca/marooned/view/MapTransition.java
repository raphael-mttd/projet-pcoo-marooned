package fr.uca.marooned.view;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;

/** Défilement entre deux cartes : l'ancienne sort d'un côté pendant que la nouvelle entre de l'autre. */
public class MapTransition implements Disposable {
    private static final float WIDTH = 640;
    private static final float HEIGHT = 480;
    private static final float DURATION = 0.7f; // en secondes

    private final TextureRegion oldView; // image de l'ancienne carte
    private final Vector2 side; // côté du portail : (1, 0) = droite, (0, -1) = bas...
    private final SpriteBatch batch = new SpriteBatch();
    private final Matrix4 screen = new Matrix4().setToOrtho2D(0, 0, WIDTH, HEIGHT);
    private float time;

    public MapTransition(TextureRegion oldView, Vector2 side) {
        this.oldView = oldView;
        this.side = side;
    }

    public void update(float delta) {
        time += Math.min(delta, 1 / 30f);
    }

    public boolean isFinished() {
        return time >= DURATION;
    }

    public Vector2 getSide() {
        return side;
    }

    /** Décale la caméra pour que la nouvelle carte commence là où l'ancienne s'arrête. */
    public void shiftCamera(OrthographicCamera camera) {
        camera.position.x -= side.x * (WIDTH - slide(WIDTH));
        camera.position.y -= side.y * (HEIGHT - slide(HEIGHT));
        camera.update();
    }

    /** Dessine l'ancienne carte, poussée hors de l'écran. */
    public void renderOldView() {
        batch.setProjectionMatrix(screen);
        batch.disableBlending(); // image opaque
        batch.begin();
        batch.draw(oldView, -side.x * slide(WIDTH), -side.y * slide(HEIGHT), WIDTH, HEIGHT);
        batch.end();
    }

    /** Distance déjà défilée sur une longueur donnée, avec un départ et une arrivée en douceur. */
    private float slide(float length) {
        return Math.round(Interpolation.smooth.apply(Math.min(time / DURATION, 1)) * length);
    }

    @Override
    public void dispose() {
        batch.dispose();
        oldView.getTexture().dispose();
    }
}
