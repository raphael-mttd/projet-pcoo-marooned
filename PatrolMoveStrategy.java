package fr.uca.marooned.model;

public class PatrolMoveStrategy implements MoveStrategy {
    private final float originX;
    private final float radius;
    private int direction = 1;

    public PatrolMoveStrategy(float originX, float radius) {
        this.originX = originX;
        this.radius = Math.max(0f, radius);
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (!(entity instanceof Movable movable) || delta <= 0f || radius == 0f) {
            return;
        }
        float minX = originX - radius;
        float maxX = originX + radius;
        float nextX = entity.getX() + direction * movable.getSpeed() * delta;
        if (nextX <= minX) {
            nextX = minX;
            direction = 1;
        } else if (nextX >= maxX) {
            nextX = maxX;
            direction = -1;
        }
        entity.setPosition(nextX, entity.getY());
    }
}