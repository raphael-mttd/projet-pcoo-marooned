package fr.uca.marooned.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;

public class PlayerController extends InputAdapter {

    private final Vector2 direction = new Vector2();
    private boolean interactRequested;
    private boolean attackRequested;
    private boolean refuseRequested;
    private boolean healRequested;
    private boolean pauseRequested;
    private int choiceRequested; // 1, 2 ou 3, ou 0 si aucune
    private boolean helpRequested;
    private final CollisionSystem collisionSystem;
    private final Rectangle box = new Rectangle();

    public PlayerController(CollisionSystem collisionSystem) {
        this.collisionSystem = collisionSystem;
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

    /** Vrai une seule fois par appui sur Espace. */
    public boolean consumeAttack() {
        boolean requested = attackRequested;
        attackRequested = false;
        return requested;
    }

    /** Vrai une seule fois par appui sur X. */
    public boolean consumeRefuse() {
        boolean requested = refuseRequested;
        refuseRequested = false;
        return requested;
    }

    /** Vrai une seule fois par appui sur F. */
    public boolean consumeHeal() {
        boolean requested = healRequested;
        healRequested = false;
        return requested;
    }

    /** 1, 2 ou 3, une seule fois par appui sur cette touche, sinon 0. */
    public int consumeChoice() {
        int requested = choiceRequested;
        choiceRequested = 0;
        return requested;
    }

    /** Vrai une seule fois par appui sur Échap. */
    public boolean consumePause() {
        boolean requested = pauseRequested;
        pauseRequested = false;
        return requested;
    }

    /** Vrai une seule fois par appui sur G. */
    public boolean consumeHelp() {
        boolean requested = helpRequested;
        helpRequested = false;
        return requested;
    }

    @Override
    public boolean keyDown(int keycode) {
        if (keycode == Keys.E) {
            interactRequested = true;
            return true;
        }
        if (keycode == Keys.SPACE) {
            attackRequested = true;
            return true;
        }
        if (keycode == Keys.X) {
            refuseRequested = true;
            return true;
        }
        if (keycode == Keys.F) {
            healRequested = true;
            return true;
        }
        // Touches du haut du clavier (sans Maj, même en AZERTY) ou pavé numérique
        if (keycode >= Keys.NUM_1 && keycode <= Keys.NUM_3) {
            choiceRequested = keycode - Keys.NUM_1 + 1;
            return true;
        }
        if (keycode >= Keys.NUMPAD_1 && keycode <= Keys.NUMPAD_3) {
            choiceRequested = keycode - Keys.NUMPAD_1 + 1;
            return true;
        }
        if (keycode == Keys.ESCAPE) {
            pauseRequested = true;
            return true;
        }
        if (keycode == Keys.G) {
            helpRequested = true;
            return true;
        }
        return false;
    }

    private boolean isPressed(int key, int alternative) {
        return (
            Gdx.input.isKeyPressed(key) || Gdx.input.isKeyPressed(alternative)
        );
    }

    /** Déplace le joueur selon les touches enfoncées, sans traverser les murs. */
    public void update(Player player, float delta) {
        Vector2 dir = getDirection();
        float distance = player.getSpeed() * Math.min(delta, 1 / 30f);
        player.move(dir.x * distance, dir.y * distance);

        box.set(
            player.getX(),
            player.getY(),
            player.getWidth(),
            player.getHeight()
        );
        collisionSystem.resolve(box);
        player.setPosition(box.x, box.y);
    }
}
