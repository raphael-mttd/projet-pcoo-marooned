package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/** Animation de marche d'un personnage, à partir d'une planche de 3 x 4 images. */
public class WalkAnimation implements Disposable {
        private static final int FRAME_SIZE = 32;
        private static final float FRAME_DURATION = 0.15f;
        // Lignes de la planche, de haut en bas
        private static final int DOWN = 0;
        private static final int LEFT = 1;
        private static final int RIGHT = 2;
        private static final int UP = 3;

        private final Texture sheet;
        private final Array<Animation<TextureRegion>> walk = new Array<>();
        private int facing = DOWN;
        private float walkTime;

        public WalkAnimation(String path) {
                sheet = new Texture(Gdx.files.internal(path));
                for (TextureRegion[] row : TextureRegion.split(sheet, FRAME_SIZE, FRAME_SIZE)) {
                        walk.add(new Animation<>(FRAME_DURATION, new Array<>(row), Animation.PlayMode.LOOP_PINGPONG));
                }
        }

        /** Image à afficher : à l'arrêt si la direction est nulle, sinon en train de marcher. */
        public TextureRegion getFrame(Vector2 direction, float delta) {
                if (direction.isZero()) {
                        walkTime = 0;
                        return walk.get(facing).getKeyFrames()[1]; // image du milieu = à l'arrêt
                }
                walkTime += delta;
                if (direction.x < 0) facing = LEFT;
                else if (direction.x > 0) facing = RIGHT;
                else facing = direction.y > 0 ? UP : DOWN;
                return walk.get(facing).getKeyFrame(walkTime + FRAME_DURATION);
        }

        @Override
        public void dispose() {
                sheet.dispose();
        }
}
