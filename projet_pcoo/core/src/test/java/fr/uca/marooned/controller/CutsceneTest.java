package fr.uca.marooned.controller;

import com.badlogic.gdx.math.Vector2;
import fr.uca.marooned.model.NPC;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CutsceneTest {
    private static final float FRAME = 1 / 60f; // durée d'une image

    // Le trajet passe par le milieu bas de l'acteur : ici (10, 0) au départ
    private final NPC actor = npc("barnaby", 0, 0);
    private final List<Vector2> path = List.of(new Vector2(70, 0), new Vector2(70, 60));

    @Test
    public void actorFollowsEveryPointThenStops() {
        Cutscene cutscene = new Cutscene(actor, path, 60);
        run(cutscene, 30); // 30 pixels sur les 120 du trajet
        assertEquals(30, actor.getX(), 0.01f);
        assertEquals(0, actor.getY(), 0.01f);
        assertEquals(0.25f, cutscene.getProgress(), 0.01f);
        assertFalse(cutscene.isFinished());

        run(cutscene, 200);
        assertTrue(cutscene.isFinished());
        assertEquals(60, actor.getX(), 0.01f);
        assertEquals(60, actor.getY(), 0.01f);
        assertEquals(1, cutscene.getProgress(), 0.01f);
    }

    @Test
    public void passengersKeepTheirPlaceNextToTheActor() {
        NPC passenger = npc("edward", 5, 8);
        run(new Cutscene(actor, path, 60, passenger), 200);
        assertEquals(65, passenger.getX(), 0.01f);
        assertEquals(68, passenger.getY(), 0.01f);
    }

    @Test
    public void slowFrameDoesNotMakeTheActorJump() {
        new Cutscene(actor, path, 60).update(5); // le jeu s'est figé 5 secondes
        assertEquals(2, actor.getX(), 0.01f);
    }

    @Test
    public void emptyPathIsAlreadyFinished() {
        Cutscene cutscene = new Cutscene(actor, List.of(), 60);
        cutscene.update(FRAME);
        assertTrue(cutscene.isFinished());
        assertEquals(1, cutscene.getProgress(), 0);
        assertEquals(0, actor.getX(), 0);
    }

    private void run(Cutscene cutscene, int frames) {
        for (int i = 0; i < frames; i++) {
            cutscene.update(FRAME);
        }
    }

    private static NPC npc(String id, float x, float y) {
        return new NPC(id, id, id, id, x, y, 20, 24, null);
    }
}
