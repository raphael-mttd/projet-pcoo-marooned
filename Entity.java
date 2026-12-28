package fr.uca.marooned.model;

import java.util.Objects;

public abstract class Entity {
    private final String id;
    private final String type;
    private float x;
    private float y;
    private final float width;
    private final float height;

    protected Entity(String id, String type, float x, float y, float width, float height) {
        this.id = Objects.requireNonNull(id, "id requis");
        this.type = Objects.requireNonNull(type, "type requis");
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    public abstract void update(float delta);

    public String getId() { return id; }
    public String getType() { return type; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }

    public void setPosition(float x, float y) {
        this.x = x;
        this.y = y;
    }
}