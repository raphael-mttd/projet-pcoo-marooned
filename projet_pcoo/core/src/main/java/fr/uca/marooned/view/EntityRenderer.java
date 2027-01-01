package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Texture.TextureFilter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.controller.AmbushMoveStrategy;
import fr.uca.marooned.controller.BossMoveStrategy;
import fr.uca.marooned.controller.FleeMoveStrategy;
import fr.uca.marooned.controller.PuzzleController.Light;
import fr.uca.marooned.controller.SpawnPatrolStrategy;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Campfire;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.EscapeRope;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.model.PressurePlate;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.model.Sign;
import fr.uca.marooned.model.WorldItem;
import java.util.HashMap;
import java.util.Map;

public class EntityRenderer implements Disposable {

        private static final int FRAME_SIZE = 32;
        private static final int STEP_LENGTH = 6; // un pas de monstre, en pixels
        private static final int STRIKE_SIZE = 48; // taille de l'image d'un coup
        private static final int STRIKE_DISTANCE = 22; // le bout du coup arrive à 36 pixels du centre d'Edward
        private static final int NUMBER_RISE = 14; // de combien monte le nombre de dégâts, en pixels
        private static final int ITEM_JUMP = 14; // hauteur du saut d'un objet qui apparaît, en pixels
        private static final String CRAB = "giant_crab"; // marche toujours de côté
        private static final float CRAB_CENTER = 12.5f; // milieu du crabe dans son image, à partir du bas
        private static final float SIGNAL_BLINK = 0.1f; // durée d'un clignotement du boss avant sa charge
        private static final int LOOT_SIZE = 20; // taille de l'objet sur le dos du voleur
        private static final int LOOT_HEIGHT = 8; // de combien il dépasse au-dessus du voleur
        private static final float SWEAT_DURATION = 0.2f; // durée d'une image des gouttes de sueur
        private static final int SWEAT_HEIGHT = 2;
        private static final int DIRT_FRAMES = 8; // changements d'image de la terre pendant une sortie du sol
        private static final int FLAME_FRAMES = 3; // images de la flamme, côte à côte
        private static final float FLAME_DURATION = 0.15f; // durée d'une image de la flamme, en secondes
        private static final Color HEALED = new Color(0.45f, 1, 0.45f, 1); // teinte d'Edward après un soin
        private static final float NUMBER_SCALE = 1.2f; // taille du nombre, 1 = taille normale de la police
        private static final int NUMBER_SHIFT = 8; // décalage du nombre vers le côté touché, en pixels

        private final SpriteBatch batch = new SpriteBatch();
        private final BitmapFont font = new BitmapFont(); // police intégrée de LibGDX
        private final WalkAnimation edward = new WalkAnimation("sprites/edward.png");
        private final WalkAnimation barnaby = new WalkAnimation("sprites/barnaby_walk.png");
        private static final int DOOR_FRAMES = 6; // images de door.png, de fermée à ouverte
        private static final int DOOR_HINGE = 24; // place du gond dans chaque image, en pixels depuis la gauche
        private static final int GATE_RISE = 30; // de combien la grille remonte : ses pointes dépassent encore de la poutre
        private static final int BEAM_HEIGHT = 36; // hauteur de la poutre au-dessus du sol
        private final Texture door = new Texture(Gdx.files.internal("sprites/door.png"));
        private final Texture boat = new Texture(Gdx.files.internal("sprites/boat.png"));
        private final TextureRegion punch = new TextureRegion(new Texture(Gdx.files.internal("sprites/punch.png")));
        private final TextureRegion slash = new TextureRegion(new Texture(Gdx.files.internal("sprites/slash.png")));
        private float flameTime; // temps écoulé, pour animer les feux de camp
        private final Map<String, Texture> sprites = new HashMap<>(); // images déjà chargées

        public EntityRenderer() {
                font.getData().setScale(NUMBER_SCALE);
                font.getRegion().getTexture().setFilter(TextureFilter.Linear, TextureFilter.Linear); // agrandi sans crénelage
        }

        /** Dessine Edward, teinté en vert quand il vient de se soigner. */
        public void draw(Player player, Vector2 direction, float delta, boolean healed, Matrix4 projection) {
                batch.setColor(healed ? HEALED : Color.WHITE);
                drawWalking(player, edward.getFrame(direction, delta), projection);
                batch.setColor(Color.WHITE);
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
                        entity.getX() + (entity.getWidth() - frame.getRegionWidth()) / 2,
                        entity.getY() - 2
                );
                batch.end();
        }

        /** Dessine un objet au sol, avec l'image sprites/identifiant.png.
         * Pendant son apparition (progress va de 0 à 1), il grandit, saute et brille. */
        public void drawItem(WorldItem item, float progress, Matrix4 projection) {
                float size = FRAME_SIZE * Math.min(2 * progress, 1); // taille normale à la moitié
                float jump = ITEM_JUMP * MathUtils.sin(MathUtils.PI * progress);
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.setColor(progress < 1 ? Color.GOLD : Color.WHITE);
                batch.draw(spriteOf(item.getItemId()), item.getX() + (item.getWidth() - size) / 2,
                                item.getY() + (item.getHeight() - size) / 2 + jump, size, size);
                batch.setColor(Color.WHITE);
                batch.end();
        }

        /** Dessine un monstre, avec sprites/type.png : deux images côte à côte, alternées quand il avance.
         * Il est teinté en rouge quand il vient d'être touché. */
        public void drawMonster(Monster monster, boolean hurt, Matrix4 projection) {
                if (AmbushMoveStrategy.isUnderground(monster)
                                && monster.getMoveStrategy() instanceof AmbushMoveStrategy ambush) {
                        drawRising(monster, ambush.getProgress(), projection);
                        return;
                }
                int step = ((int) (monster.getX() / STEP_LENGTH) + (int) (monster.getY() / STEP_LENGTH)) % 2;
                int size = sizeOf(monster);
                TextureRegion frame = new TextureRegion(spriteOf(monster.getMonsterType()), step * size, 0, size, size);
                batch.setColor(hurt ? Color.SCARLET : colorOf(monster));
                if (isTurnedCrab(monster)) {
                        drawTurned(monster, frame, projection);
                } else {
                        drawWalking(monster, frame, projection);
                }
                batch.setColor(Color.WHITE);
        }

        /** Taille de l'image d'un monstre : 32 pixels, ou plus pour un boss. */
        private int sizeOf(Monster monster) {
                return spriteOf(monster.getMonsterType()).getHeight();
        }

        /** Un boss clignote en orange avant de charger, et devient gris quand il récupère. */
        private Color colorOf(Monster monster) {
                if (monster.getMoveStrategy() instanceof BossMoveStrategy boss) {
                        switch (boss.getPhase()) {
                                case AIM: return (int) (boss.getTime() / SIGNAL_BLINK) % 2 == 0 ? Color.ORANGE : Color.WHITE;
                                case REST: return Color.GRAY;
                                default: break;
                        }
                }
                return Color.WHITE;
        }

        /** Monstre qui sort du sol : on ne voit que le haut de son image, de plus en plus grand,
         * derrière un tas de terre. Caché (progress vaut 0), il ne reste que la terre. */
        private void drawRising(Monster monster, float progress, Matrix4 projection) {
                TextureRegion top = new TextureRegion(spriteOf(monster.getMonsterType()),
                                0, 0, FRAME_SIZE, (int) (progress * FRAME_SIZE));
                int shake = progress > 0 ? (int) (progress * DIRT_FRAMES) % 2 : 0; // 1 : la terre vole
                TextureRegion dirt = new TextureRegion(spriteOf("dirt"), shake * FRAME_SIZE, 0, FRAME_SIZE, FRAME_SIZE);
                drawWalking(monster, top, projection);
                drawWalking(monster, dirt, projection);
        }

        /** Dessine l'objet volé sur le dos du voleur, et des gouttes de sueur quand il est essoufflé. */
        public void drawLoot(Monster thief, String itemId, Matrix4 projection) {
                float x = thief.getX() + thief.getWidth() / 2;
                float y = thief.getY() + thief.getHeight() / 2;
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(spriteOf(itemId), x - LOOT_SIZE / 2f, y - LOOT_SIZE / 2f + LOOT_HEIGHT, LOOT_SIZE, LOOT_SIZE);
                if (thief.getMoveStrategy() instanceof FleeMoveStrategy flee && flee.getPhase() == FleeMoveStrategy.Phase.TIRED) {
                        int frame = (int) (flee.getTime() / SWEAT_DURATION) % 2;
                        batch.draw(new TextureRegion(spriteOf("sweat"), frame * FRAME_SIZE, 0, FRAME_SIZE, FRAME_SIZE),
                                        x - FRAME_SIZE / 2f, y + SWEAT_HEIGHT);
                }
                batch.end();
        }

        /** Un crabe marche de côté : s'il va de haut en bas, son corps doit être tourné. */
        private boolean isTurnedCrab(Monster monster) {
                if (!CRAB.equals(monster.getMonsterType())) {
                        return false;
                }
                return monster.getMoveStrategy() instanceof SpawnPatrolStrategy patrol && patrol.isVertical()
                                || monster.getMoveStrategy() instanceof FleeMoveStrategy flee && flee.isVertical();
        }

        /** Image tournée d'un quart de tour, le haut vers la droite, centrée sur la boîte de collision. */
        private void drawTurned(Entity entity, TextureRegion frame, Matrix4 projection) {
                float half = FRAME_SIZE / 2f;
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(frame, entity.getX() + entity.getWidth() / 2 - CRAB_CENTER,
                                entity.getY() + entity.getHeight() / 2 - half,
                                half, half, FRAME_SIZE, FRAME_SIZE, 1, 1, -90);
                batch.end();
        }

        /** Dessine le coup d'Edward, de poing ou de coutelas : l'image, tournée vers la droite, pivote vers la cible. */
        public void drawStrike(Player player, Vector2 aim, Matrix4 projection) {
                TextureRegion image = player.hasItem(Player.CUTLASS_ITEM_ID) ? slash : punch;
                float half = STRIKE_SIZE / 2f;
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(image, player.getX() + player.getWidth() / 2 - half + aim.x * STRIKE_DISTANCE,
                                player.getY() + player.getHeight() / 2 - half + aim.y * STRIKE_DISTANCE,
                                half, half, STRIKE_SIZE, STRIKE_SIZE, 1, 1, aim.angleDeg());
                batch.end();
        }

        /** Dessine les dégâts en blanc au centre du monstre, un peu décalés du côté touché.
         * Un coup sans effet donne un « 0 » gris au-dessus de sa tête. */
        public void drawDamage(Monster monster, int damage, Vector2 side, float progress, Matrix4 projection) {
                float x = monster.getX() + monster.getWidth() / 2;
                if (damage == 0) {
                        drawNumber("0", Color.LIGHT_GRAY, x, monster.getY() + sizeOf(monster) + 4, progress, projection);
                        return;
                }
                drawNumber("-" + damage, Color.WHITE, x + side.x * NUMBER_SHIFT,
                                monster.getY() - 2 + sizeOf(monster) / 2f + side.y * NUMBER_SHIFT, progress, projection);
        }

        /** Dessine les points de vie rendus, en vert au-dessus de la tête d'Edward. */
        public void drawHeal(Player player, int amount, float progress, Matrix4 projection) {
                drawNumber("+" + amount, Color.GREEN, player.getX() + player.getWidth() / 2,
                                player.getY() + FRAME_SIZE + 4, progress, projection);
        }

        /** Dessine un nombre centré sur ce point. Il monte et s'évapore :
         * il s'efface de plus en plus vite (progress va de 0 à 1). */
        private void drawNumber(String text, Color color, float x, float centerY, float progress, Matrix4 projection) {
                float alpha = 1 - progress * progress;
                float y = centerY + font.getCapHeight() / 2 + progress * NUMBER_RISE;
                batch.setProjectionMatrix(projection);
                batch.begin();
                font.setColor(0, 0, 0, alpha); // ombre, pour rester lisible sur le sable
                font.draw(batch, text, x + 1, y - 1, 0, Align.center, false);
                font.setColor(color.r, color.g, color.b, alpha);
                font.draw(batch, text, x, y, 0, Align.center, false);
                batch.end();
        }

        /** Image sprites/identifiant.png, chargée une seule fois. */
        private Texture spriteOf(String id) {
                return sprites.computeIfAbsent(id, key -> new Texture(Gdx.files.internal("sprites/" + key + ".png")));
        }

        /** Dessine le bateau, soulevé de rise pixels par la vague qui passe dessous. La voile dépasse de son rectangle Tiled. */
        public void drawBoat(Boat entity, float rise, Matrix4 projection) {
                Texture swell = spriteOf("swell");
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(boat, entity.getX(), entity.getY() + rise);
                batch.setColor(1, 1, 1, rise / WorldRenderer.WAVE_HEIGHT); // la vague est bien visible quand le bateau est en haut
                batch.draw(swell, entity.getX() + (boat.getWidth() - swell.getWidth()) / 2f, entity.getY() - 5 + rise / 2);
                batch.setColor(Color.WHITE);
                batch.end();
        }

        /** Dessine un feu de camp, avec sprites/campfire.png : les images de la flamme se suivent en boucle. */
        public void drawCampfire(Campfire campfire, float delta, Matrix4 projection) {
                flameTime += delta;
                int frame = (int) (flameTime / FLAME_DURATION) % FLAME_FRAMES;
                drawWalking(campfire, new TextureRegion(spriteOf("campfire"),
                                frame * FRAME_SIZE, 0, FRAME_SIZE, FRAME_SIZE), projection);
        }

        public void drawSign(Sign sign, Matrix4 projection) {
                drawWalking(sign, new TextureRegion(spriteOf("sign")), projection);
        }

        /** Dessine la corde, accrochée en haut de sa zone. Pendant son apparition (progress de 0 à 1), elle descend du plafond. */
        public void drawRope(EscapeRope rope, float progress, Matrix4 projection) {
                Texture sprite = spriteOf("escape_rope");
                int visible = Math.round(sprite.getHeight() * progress); // seul le bas de la corde est déjà sorti
                TextureRegion end = new TextureRegion(sprite, 0, sprite.getHeight() - visible, sprite.getWidth(), visible);
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(end, rope.getX() + (rope.getWidth() - sprite.getWidth()) / 2,
                                rope.getY() + rope.getHeight() - visible);
                batch.end();
        }

        /** Dessine la terre brûlée autour d'un feu de camp, centrée sous lui. */
        public void drawScorch(Campfire campfire, Matrix4 projection) {
                Texture scorch = spriteOf("scorch");
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(scorch, campfire.getX() + (campfire.getWidth() - scorch.getWidth()) / 2,
                                campfire.getY() + (campfire.getHeight() - scorch.getHeight()) / 2);
                batch.end();
        }

        /** Dessine une dalle : dans plates.png, une colonne par symbole et une ligne par éclairage. */
        public void drawPlate(PressurePlate plate, Light light, Matrix4 projection) {
                TextureRegion image = new TextureRegion(spriteOf("plates"), plate.getSymbol().ordinal() * FRAME_SIZE,
                                light.ordinal() * FRAME_SIZE, FRAME_SIZE, FRAME_SIZE);
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(image, plate.getX(), plate.getY(), plate.getWidth(), plate.getHeight());
                batch.end();
        }

        /** Dessine une grille et la poutre au-dessus. En s'ouvrant (progress va de 0 à 1), la grille remonte
         * derrière la poutre : on ne dessine que le bas de son image. */
        public void drawGate(PuzzleGate gate, float progress, Matrix4 projection) {
                Texture bars = spriteOf("gate");
                int rise = (int) (progress * GATE_RISE);
                batch.setProjectionMatrix(projection);
                batch.begin();
                batch.draw(new TextureRegion(bars, 0, rise, bars.getWidth(), bars.getHeight() - rise),
                                gate.getX(), gate.getY() + rise);
                Texture beam = spriteOf("gate_beam");
                batch.draw(beam, gate.getX() + (gate.getWidth() - beam.getWidth()) / 2, gate.getY() + BEAM_HEIGHT);
                batch.end();
        }

        /** Dessine une porte, le pied de ses os au bas de son rectangle Tiled. Elle pivote en s'ouvrant (progress va de 0 à 1). */
        public void drawDoor(Door entity, float progress, Matrix4 projection) {
                int frame = Math.round(progress * (DOOR_FRAMES - 1));
                batch.setProjectionMatrix(projection);
                batch.begin();
                int width = door.getWidth() / DOOR_FRAMES;
                batch.draw(door, entity.getX() + entity.getWidth() / 2 - DOOR_HINGE, entity.getY(),
                        frame * width, 0, width, door.getHeight());
                batch.end();
        }

        @Override
        public void dispose() {
                batch.dispose();
                font.dispose();
                edward.dispose();
                barnaby.dispose();
                boat.dispose();
                door.dispose();
                punch.getTexture().dispose();
                slash.getTexture().dispose();
                for (Texture sprite : sprites.values()) {
                        sprite.dispose();
                }
        }
}
