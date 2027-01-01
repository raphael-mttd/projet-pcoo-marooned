package fr.uca.marooned.controller;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Rectangle;
import fr.uca.marooned.model.Player;
import fr.uca.marooned.physics.CollisionSystem;
import java.lang.reflect.Proxy;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PlayerControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image
    private static final float DELTA = 0.001f; // écart toléré entre deux float

    private final Set<Integer> pressed = new HashSet<>(); // touches enfoncées
    private final Player player = new Player("edward", 100, 100, 16, 24, 100, 120); // 2 pixels par image
    // Un mur à 5 pixels à droite d'Edward, sur une carte de 400 x 400
    private final PlayerController controller = new PlayerController(
            new CollisionSystem(List.of(new Rectangle(121, 50, 20, 200)), 400, 400));
    private Input realInput;

    /** Remplace le clavier de LibGDX, qui n'existe pas sans fenêtre de jeu. */
    @Before
    public void replaceKeyboard() {
        realInput = Gdx.input;
        Gdx.input = (Input) Proxy.newProxyInstance(Input.class.getClassLoader(), new Class<?>[] {Input.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("isKeyPressed")) {
                        return pressed.contains((Integer) args[0]);
                    }
                    throw new UnsupportedOperationException(method.getName());
                });
    }

    @After
    public void restoreKeyboard() {
        Gdx.input = realInput;
    }

    @Test
    public void withoutKeysEdwardStaysStill() {
        controller.update(player, FRAME);
        assertPosition(100, 100);
    }

    @Test
    public void arrowsAndLettersMoveTheSameWay() {
        assertDirection(-1, 0, Keys.LEFT);
        assertDirection(-1, 0, Keys.A);
        assertDirection(1, 0, Keys.RIGHT);
        assertDirection(1, 0, Keys.D);
        assertDirection(0, 1, Keys.UP);
        assertDirection(0, 1, Keys.W);
        assertDirection(0, -1, Keys.DOWN);
        assertDirection(0, -1, Keys.S);
    }

    @Test
    public void oppositeKeysCancelOut() {
        assertDirection(0, 0, Keys.LEFT, Keys.RIGHT);
    }

    @Test
    public void diagonalIsNotFaster() {
        pressed.addAll(List.of(Keys.LEFT, Keys.UP));
        controller.update(player, FRAME);
        assertEquals(2, Math.hypot(player.getX() - 100, player.getY() - 100), DELTA);
    }

    @Test
    public void wallStopsEdward() {
        pressed.add(Keys.RIGHT);
        for (int i = 0; i < 30; i++) {
            controller.update(player, FRAME);
        }
        assertPosition(105, 100); // son bord droit touche le mur, à 121
    }

    @Test
    public void slowFrameDoesNotMakeEdwardJump() {
        pressed.add(Keys.LEFT);
        controller.update(player, 5); // le jeu s'est figé 5 secondes
        assertPosition(96, 100);
    }

    @Test
    public void interactIsConsumedOnlyOnce() {
        assertFalse(controller.consumeInteract());
        assertTrue(controller.keyDown(Keys.E));
        assertTrue(controller.consumeInteract());
        assertFalse(controller.consumeInteract());
    }

    @Test
    public void attackIsConsumedOnlyOnce() {
        assertFalse(controller.consumeAttack());
        assertTrue(controller.keyDown(Keys.SPACE));
        assertFalse(controller.consumeInteract()); // Espace n'est pas la touche E
        assertTrue(controller.consumeAttack());
        assertFalse(controller.consumeAttack());
    }

    @Test
    public void refuseIsConsumedOnlyOnce() {
        assertFalse(controller.consumeRefuse());
        assertTrue(controller.keyDown(Keys.X));
        assertTrue(controller.consumeRefuse());
        assertFalse(controller.consumeRefuse());
    }

    @Test
    public void healIsConsumedOnlyOnce() {
        assertFalse(controller.consumeHeal());
        assertTrue(controller.keyDown(Keys.F));
        assertTrue(controller.consumeHeal());
        assertFalse(controller.consumeHeal());
    }

    @Test
    public void pauseIsConsumedOnlyOnce() {
        assertFalse(controller.consumePause());
        assertTrue(controller.keyDown(Keys.ESCAPE));
        assertTrue(controller.consumePause());
        assertFalse(controller.consumePause());
    }

    @Test
    public void helpIsConsumedOnlyOnce() {
        assertFalse(controller.consumeHelp());
        assertTrue(controller.keyDown(Keys.G));
        assertTrue(controller.consumeHelp());
        assertFalse(controller.consumeHelp());
    }

    @Test
    public void otherKeysDoNotInteract() {
        assertFalse(controller.keyDown(Keys.H));
        assertFalse(controller.consumeInteract());
    }

    private void assertDirection(float x, float y, Integer... keys) {
        pressed.clear();
        pressed.addAll(List.of(keys));
        assertEquals(x, controller.getDirection().x, DELTA);
        assertEquals(y, controller.getDirection().y, DELTA);
    }

    private void assertPosition(float x, float y) {
        assertEquals(x, player.getX(), DELTA);
        assertEquals(y, player.getY(), DELTA);
    }

    @Test
    public void numberKeysChooseAnAnswerOnlyOnce() {
        controller.keyDown(com.badlogic.gdx.Input.Keys.NUM_2);
        assertEquals(2, controller.consumeChoice());
        assertEquals(0, controller.consumeChoice());
        controller.keyDown(com.badlogic.gdx.Input.Keys.NUMPAD_3);
        assertEquals(3, controller.consumeChoice());
    }
}
