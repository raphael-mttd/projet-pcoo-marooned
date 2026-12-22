package fr.uca.marooned.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.physics.CollisionSystem;

public class PlayerController extends InputAdapter {
    private final Vector2 direction = new Vector2();
    private boolean interactRequested;
	private final CollisionSystem collisionSystem;
	private final float speed;

	public PlayerController(CollisionSystem collisionSystem, float speed) {
	    this.collisionSystem = collisionSystem;
	    this.speed = speed;
	}
	
    /** Direction voulue, de longueur 1 (ou 0 si aucune touche). */
    public Vector2 getDirection() {
        direction.setZero();
        if (isPressed(Keys.LEFT, Keys.A)) direction.x -= 1;
        if (isPressed(Keys.RIGHT, Keys.D)) direction.x += 1;
        if (isPressed(Keys.DOWN, Keys.S)) direction.y -= 1;
        if (isPressed(Keys.UP, Keys.W)) direction.y += 1;
        return direction.nor();
    }

    /** Vrai une seule fois par appui sur E. */
    public boolean consumeInteract() {
        boolean requested = interactRequested;
        interactRequested = false;
        return requested;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.E) {
            interactRequested = true;
            return true;
        }
        return false;
    }

    private boolean isPressed(int key, int alternative) {
        return Gdx.input.isKeyPressed(key) || Gdx.input.isKeyPressed(alternative);
    }

    /** Déplace le joueur selon les touches enfoncées, sans traverser les murs. */
	public void update(Rectangle player, float delta) {
	    Vector2 dir = getDirection();
	    float distance = speed * Math.min(delta, 1 / 30f);
	    player.x += dir.x * distance;
	    player.y += dir.y * distance;
	    collisionSystem.resolve(player);
	}
	
	/* apres dev 2
	public void update(Player player, float delta) {
	    Vector2 move = getDirection();                      // toi : lire le clavier
	    float distance = player.getSpeed() * delta;
	    player.move(move.x * distance, move.y * distance);  // dev 2 : changer la position
	    // puis toi : corriger avec CollisionSystem
	}
	*/
}
