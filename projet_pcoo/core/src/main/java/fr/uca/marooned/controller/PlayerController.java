package fr.uca.marooned.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

public class PlayerController extends InputAdapter {
    private final Vector2 direction = new Vector2();
    private boolean interactRequested;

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
}
