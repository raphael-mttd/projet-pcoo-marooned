package fr.uca.marooned.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import fr.uca.marooned.model.Entity;
import fr.uca.marooned.model.NPC;
import fr.uca.marooned.model.WorldItem;
import fr.uca.marooned.model.Door;
import fr.uca.marooned.model.Boat;
import java.util.HashMap;
import java.util.Map;

public class EntityRenderer implements Disposable {

	private static final int FRAME_SIZE = 32;
	private static final float FRAME_DURATION = 0.15f;
	// Lignes de la planche, de haut en bas
	private static final int DOWN = 0;
	private static final int LEFT = 1;
	private static final int RIGHT = 2;
	private static final int UP = 3;

	private final SpriteBatch batch = new SpriteBatch();
	private final Texture sheet = new Texture(
		Gdx.files.internal("sprites/edward.png")
	);
	private final Texture npcSheet = new Texture(
		Gdx.files.internal("sprites/barnaby.png")
	);
	private final Texture door = new Texture(Gdx.files.internal("sprites/door.png"));
	private final Texture boat = new Texture(Gdx.files.internal("sprites/boat.png"));
	private final Map<String, Texture> itemSprites = new HashMap<>(); // images déjà chargées
	private final Array<Animation<TextureRegion>> walk = new Array<>();
	private int facing = DOWN;
	private float walkTime;

	public EntityRenderer() {
		for (TextureRegion[] row : TextureRegion.split(
			sheet,
			FRAME_SIZE,
			FRAME_SIZE
		)) {
			walk.add(
				new Animation<>(
					FRAME_DURATION,
					new Array<>(row),
					Animation.PlayMode.LOOP_PINGPONG
				)
			);
		}
	}

	public void draw(
		Entity entity,
		Vector2 direction,
		float delta,
		Matrix4 projection
	) {
		boolean moving = !direction.isZero();
		if (moving) {
			walkTime += delta;
			if (direction.x < 0) facing = LEFT;
			else if (direction.x > 0) facing = RIGHT;
			else facing = direction.y > 0 ? UP : DOWN;
		} else {
			walkTime = 0;
		}
		// Image 1 (milieu) = personnage à l'arrêt
		TextureRegion frame = moving
			? walk.get(facing).getKeyFrame(walkTime + FRAME_DURATION)
			: walk.get(facing).getKeyFrames()[1];

		batch.setProjectionMatrix(projection);
		batch.begin();
		// Image centrée sur la boîte de collision, pieds alignés en bas
		batch.draw(
			frame,
			entity.getX() + (entity.getWidth() - FRAME_SIZE) / 2,
			entity.getY() - 2
		);
		batch.end();
	}

	public void drawNpc(NPC npc, Matrix4 projection) {
		batch.setProjectionMatrix(projection);
		batch.begin();
		batch.draw(
			npcSheet,
			npc.getX() + (npc.getWidth() - FRAME_SIZE) / 2,
			npc.getY() - 2
		);
		batch.end();
	}

	/** Dessine un objet au sol, avec l'image sprites/identifiant.png. */
	public void drawItem(WorldItem item, Matrix4 projection) {
	    Texture sprite = itemSprites.computeIfAbsent(
	        item.getItemId(),
	        id -> new Texture(Gdx.files.internal("sprites/" + id + ".png"))
	    );
	    batch.setProjectionMatrix(projection);
	    batch.begin();
	    batch.draw(sprite, item.getX() + (item.getWidth() - FRAME_SIZE) / 2,
	            item.getY() + (item.getHeight() - FRAME_SIZE) / 2);
	    batch.end();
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
		sheet.dispose();
		boat.dispose();
		npcSheet.dispose();door.dispose();
		for (Texture sprite : itemSprites.values()) {
		    sprite.dispose();
		}
	}
}
