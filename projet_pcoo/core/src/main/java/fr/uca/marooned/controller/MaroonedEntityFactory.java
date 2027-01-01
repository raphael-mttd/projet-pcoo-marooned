package fr.uca.marooned.controller;

import fr.uca.marooned.engine.exception.MapLoadingException;
import fr.uca.marooned.engine.factory.EntityFactory;
import fr.uca.marooned.engine.factory.TiledObjectData;
import fr.uca.marooned.model.Boat;
import fr.uca.marooned.model.Campfire;
import fr.uca.marooned.model.ChaseMoveStrategy;
import fr.uca.marooned.model.EscapeRope;
import fr.uca.marooned.model.GuardedItem;
import fr.uca.marooned.model.PressurePlate;
import fr.uca.marooned.model.PuzzleGate;
import fr.uca.marooned.model.Sign;

import java.util.List;

/** La fabrique du jeu : celle du moteur, avec en plus les types Tiled et les stratégies propres à Marooned. */
public class MaroonedEntityFactory extends EntityFactory {
    public MaroonedEntityFactory() {
        registerCreators();
        registerMoveStrategies();
    }

    private void registerCreators() {
        registerCreator("Boat", data -> new Boat(
                data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("Campfire", data -> new Campfire(
                data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("PressurePlate", data -> new PressurePlate(
                data.getId(), PressurePlate.Symbol.valueOf(data.getRequiredString("symbol").toUpperCase()),
                data.getRequiredInt("order"), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("PuzzleGate", data -> new PuzzleGate(
                data.getId(), data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("Sign", data -> new Sign(
                data.getId(), data.getRequiredString("text"),
                data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("GuardedItem", data -> new GuardedItem(
                data.getId(), data.getRequiredString("itemId"), guardsOf(data), data.getOptionalBoolean("dropped", false),
                data.getX(), data.getY(), data.getWidth(), data.getHeight()));
        registerCreator("EscapeRope", data -> new EscapeRope(
                data.getId(), data.getRequiredString("targetMap"), data.getRequiredString("targetSpawnId"), guardsOf(data),
                data.getX(), data.getY(), data.getWidth(), data.getHeight()));
    }

    /** Sans cible au départ : MonsterController donne Edward à celles qui en ont besoin. */
    private void registerMoveStrategies() {
        registerMoveStrategy("patrol", () -> new SpawnPatrolStrategy(false));
        registerMoveStrategy("patrol_vertical", () -> new SpawnPatrolStrategy(true));
        registerMoveStrategy("chase", () -> new ChaseMoveStrategy(0));
        registerMoveStrategy("ambush", AmbushMoveStrategy::new);
        registerMoveStrategy("boss", BossMoveStrategy::new);
        registerMoveStrategy("flee", FleeMoveStrategy::new);
    }

    /** Propriété « guards » : identifiants Tiled des gardiens, séparés par des virgules. */
    private static List<String> guardsOf(TiledObjectData data) throws MapLoadingException {
        return List.of(data.getRequiredString("guards").trim().split("\\s*,\\s*"));
    }
}
