package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.Monster;
import fr.uca.marooned.model.Player;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class AttackControllerTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    private final Player player = new Player("edward", 100, 100, 20, 20, 100, 150);
    private final Monster near = crab("near", 70); // à 30 pixels, à gauche
    private final Monster far = crab("far", 140); // à 40 pixels, à droite
    private final AttackController attacks = new AttackController();

    @Before
    public void setUp() {
        attacks.enterMap(List.of(far, near));
    }

    @Test
    public void nothingHappensWithoutAsking() {
        run(60);
        assertFalse(attacks.isSwinging());
        assertEquals(30, near.getHp());
    }

    @Test
    public void onlyTheNearestMonsterIsHit() {
        strike();
        assertEquals(20, near.getHp());
        assertEquals(30, far.getHp());
        assertTrue(attacks.isHurt(near));
        assertFalse(attacks.isHurt(far));
        assertEquals(-1, attacks.getAim().x, 0.001f); // le coup part vers la gauche
    }

    @Test
    public void strikesAreLimitedInTime() {
        strike();
        strike(); // trop tôt
        assertEquals(20, near.getHp());
        run(30); // une demi-seconde
        strike();
        assertEquals(10, near.getHp());
    }

    @Test
    public void deadMonsterIsNoLongerTargeted() {
        near.takeDamage(25);
        strike();
        assertFalse(near.isAlive());
        assertTrue(attacks.isHurt(near)); // encore affiché un instant
        run(30);
        assertFalse(attacks.isHurt(near));
        strike();
        assertEquals(20, far.getHp());
    }

    @Test
    public void hitMonsterIsGivenOnlyOnce() {
        assertNull(attacks.consumeHit());
        strike();
        assertSame(near, attacks.consumeHit());
        assertNull(attacks.consumeHit());
        player.setPosition(300, 100); // hors de portée
        run(30);
        strike();
        assertNull(attacks.consumeHit());
    }

    @Test
    public void onlyTheHitMonsterBlinks() {
        strike();
        assertTrue(attacks.isVisible(near)); // d'abord affiché en rouge
        run(9); // 0,15 seconde
        assertFalse(attacks.isVisible(near));
        assertTrue(attacks.isVisible(far));
        run(6); // 0,25 seconde
        assertTrue(attacks.isVisible(near));
        run(30); // l'effet est terminé
        assertFalse(attacks.isHurt(near));
        assertTrue(attacks.isVisible(near));
    }

    @Test
    public void damageIsShownForAMoment() {
        assertNull(attacks.getDamagedMonster());
        strike();
        assertSame(near, attacks.getDamagedMonster());
        assertEquals(player.getAttackDamage(), attacks.getLastDamage()); // à mains nues
        run(50); // 0,83 seconde
        assertNull(attacks.getDamagedMonster());

        int bareHands = attacks.getLastDamage();
        player.addItem(Player.CUTLASS_ITEM_ID, 1);
        strike();
        assertEquals(player.getAttackDamage(), attacks.getLastDamage());
        assertTrue(attacks.getLastDamage() > bareHands);
    }

    @Test
    public void hitSideStaysTheSameWhenEdwardTurns() {
        strike(); // le monstre est à gauche : il est touché sur son côté droit
        assertEquals(1, attacks.getHitSide().x, 0.001f);
        for (int i = 0; i < 15; i++) {
            attacks.update(player, new Vector2(0, 1), false, FRAME);
        }
        assertEquals(1, attacks.getAim().y, 0.001f); // Edward regarde ailleurs
        assertEquals(1, attacks.getHitSide().x, 0.001f);
    }

    @Test
    public void fistsDoNothingToASkeleton() {
        Monster skeleton = enterMapWithSkeleton(70);
        strike();
        assertEquals(50, skeleton.getHp());
        assertSame(skeleton, attacks.getDamagedMonster()); // affiche « 0 »
        assertEquals(0, attacks.getLastDamage());
        assertFalse(attacks.isHurt(skeleton)); // ni rouge...
        assertNull(attacks.consumeHit()); // ...ni recul
    }

    @Test
    public void cutlassHurtsASkeleton() {
        Monster skeleton = enterMapWithSkeleton(70);
        player.addItem(Player.CUTLASS_ITEM_ID, 1);
        strike();
        assertEquals(50 - player.getAttackDamage(), skeleton.getHp());
        assertTrue(attacks.isHurt(skeleton));
        assertSame(skeleton, attacks.consumeHit());
    }

    @Test
    public void skeletonOutOfReachShowsNothing() {
        enterMapWithSkeleton(180); // à 80 pixels
        strike();
        assertNull(attacks.getDamagedMonster());
    }

    @Test
    public void undergroundMonsterCannotBeHit() {
        Monster skeleton = new Monster("s1", "skeleton", 70, 100, 20, 20, 60, 0, 20, new AmbushMoveStrategy());
        attacks.enterMap(List.of(skeleton));
        player.addItem(Player.CUTLASS_ITEM_ID, 1);
        strike();
        assertEquals(60, skeleton.getHp());
        assertNull(attacks.getDamagedMonster());
    }

    private Monster enterMapWithSkeleton(float x) {
        Monster skeleton = new Monster("s1", "skeleton", x, 100, 20, 20, 50, 0, 20, null);
        skeleton.setRequiredWeaponId(Player.CUTLASS_ITEM_ID); // comme dans Tiled
        attacks.enterMap(List.of(skeleton));
        return skeleton;
    }

    @Test
    public void missedStrikeShowsNoDamage() {
        strike();
        player.setPosition(300, 100); // hors de portée
        run(30);
        strike();
        assertNull(attacks.getDamagedMonster());
    }

    @Test
    public void strikeOutOfReachHitsNothing() {
        player.setPosition(300, 100);
        attacks.update(player, new Vector2(0, 1), true, FRAME);
        assertTrue(attacks.isSwinging()); // le coup part quand même, devant Edward
        assertEquals(1, attacks.getAim().y, 0.001f);
        assertEquals(30, near.getHp());
        assertEquals(30, far.getHp());
    }

    @Test
    public void changingMapForgetsTheCurrentStrike() {
        strike();
        attacks.enterMap(List.of());
        assertFalse(attacks.isSwinging());
        assertFalse(attacks.isHurt(near));
        strike(); // aucun monstre sur la carte
        assertTrue(attacks.isSwinging());
    }

    private void strike() {
        attacks.update(player, Vector2.Zero, true, FRAME);
    }

    private void run(int frames) {
        for (int i = 0; i < frames; i++) {
            attacks.update(player, Vector2.Zero, false, FRAME);
        }
    }

    private static Monster crab(String id, float x) {
        return new Monster(id, "giant_crab", x, 100, 20, 20, 30, 0, 15, null);
    }
}
