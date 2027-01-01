package fr.uca.marooned.model;

import java.util.Objects;

/** Dalle d'une énigme : il faut marcher sur toutes les dalles de la carte, dans le bon ordre. */
public class PressurePlate extends Entity {

    /** Le dessin gravé sur la dalle. */
    public enum Symbol { SUN, MOON, STAR, WAVE }

    private final Symbol symbol;
    private final int order; // sa place dans la solution, à partir de 1

    public PressurePlate(String id, Symbol symbol, int order, float x, float y, float width, float height) {
        super(id, "PressurePlate", x, y, width, height);
        this.symbol = Objects.requireNonNull(symbol, "symbol requis");
        this.order = order;
    }

    @Override
    public void update(float delta) {
        // Une dalle ne bouge pas
    }

    public Symbol getSymbol() { return symbol; }
    public int getOrder() { return order; }
}
