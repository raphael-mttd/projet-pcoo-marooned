package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.WorldItem;
import java.util.HashMap;
import java.util.Map;

public class EntityRenderer implements Disposable {

        private static final int FRAME_SIZE = 32;
        private static final int STEP_LENGTH = 6; // un pas de monstre, en pixels

        private final SpriteBatch batch = new SpriteBatch();
        private final WalkAnimation edward = new WalkAnimation("sprites/edward.png");
        private final WalkAnimation barnaby = new WalkAnimation("sprites/barnaby_walk.png");
        private final Texture door = new Texture(Gdx.files.internal("sprites/door.png"));
        private final Texture boat = new Texture(Gdx.files.internal("sprites/boat.png"));
        private final Map<String, Texture> sprites = new HashMap<>(); // images déjà chargées

        public void draw(Player player, Vector2 direction, float delta, Matrix4 projection) {
                drawWalking(player, edward.getFrame(direction, delta), projection);
        }

        public void drawNpc(NPC npc, Vector2 direction, float delta, Matrix4 projection) {
                drawWalking(npc, barnaby.getFrame(direction, delta), projection);
        }

        /** Image centrée sur la boîte de collision, pieds alignés en bas. */
        private void drawWalking(Entity entity, TextureRegion frame, Matrix4 projection) {
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(
                        frame,
                        entity.getX() + (entity.getWidth() - FRAME_SIZE) / 2,
                        entity.getY() - 2
                );
                batch.end();
        }

        /** Dessine un objet au sol, avec l'image sprites/identifiant.png. */
        public void drawItem(WorldItem item, Matrix4 projection) {
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(spriteOf(item.getItemId()), item.getX() + (item.getWidth() - FRAME_SIZE) / 2,
                                item.getY() + (item.getHeight() - FRAME_SIZE) / 2);
                batch.end();
        }

        /** Dessine un monstre, avec sprites/type.png : deux images côte à côte, alternées quand il avance. */
        public void drawMonster(Monster monster, Matrix4 projection) {
                int step = (int) ((monster.getX() + monster.getY()) / STEP_LENGTH) % 2;
                TextureRegion frame = new TextureRegion(spriteOf(monster.getMonsterType()),
                                step * FRAME_SIZE, 0, FRAME_SIZE, FRAME_SIZE);
                drawWalking(monster, frame, projection);
        }

        /** Image sprites/identifiant.png, chargée une seule fois. */
        private Texture spriteOf(String id) {
                return sprites.computeIfAbsent(id, key -> new Texture(Gdx.files.internal("sprites/" + key + ".png")));
        }

        /** Dessine le bateau : la voile dépasse au-dessus de son rectangle Tiled. */
        public void drawBoat(Boat entity, Matrix4 projection) {
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(boat, entity.getX(), entity.getY());
                batch.end();
        }

        /** Dessine une porte fermée, à la taille de son rectangle Tiled. */
        public void drawDoor(Door entity, Matrix4 projection) {
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(door, entity.getX(), entity.getY(), entity.getWidth(), entity.getHeight());
                batch.end();
        }

        @Override
        public void dispose() {
                batch.dispose();
                edward.dispose();
                barnaby.dispose();
                boat.dispose();
                door.dispose();
                for (Texture sprite : sprites.values()) {
                        sprite.dispose();
                }
        }
}
