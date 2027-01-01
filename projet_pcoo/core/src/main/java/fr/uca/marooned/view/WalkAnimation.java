package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

/** Animation de marche d'un personnage, à partir d'une planche de 3 images sur 5 lignes (voir Facing). */
public class WalkAnimation implements Disposable {
        private static final int FRAME_SIZE = 32;
        private static final float FRAME_DURATION = 0.15f;

        private final Texture sheet;
        private final Array<Animation<TextureRegion>> walk = new Array<>(); // une animation par ligne
        private Facing facing = Facing.DOWN;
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
                        walkTime = 0; // l'image du milieu = à l'arrêt
                } else {
                        walkTime += delta;
                        facing = Facing.of(direction);
                }
                TextureRegion frame = new TextureRegion(walk.get(facing.row()).getKeyFrame(walkTime + FRAME_DURATION));
                frame.flip(facing.flipped(), false);
                return frame;
        }

        @Override
        public void dispose() {
                sheet.dispose();
        }
}
