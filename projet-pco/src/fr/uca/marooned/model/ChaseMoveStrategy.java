package fr.uca.marooned.model;

import java.util.Objects;

public class ChaseMoveStrategy implements MoveStrategy {
    private final Entity target;
    private final float aggroRadius;

    public ChaseMoveStrategy(Entity target, float aggroRadius) {
        this.target = Objects.requireNonNull(target, "target requis");
        this.aggroRadius = Math.max(0f, aggroRadius);
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (!(entity instanceof Movable movable) || delta <= 0f) {
            return;
        }
        float dx = target.getX() - entity.getX();
        float dy = target.getY() - entity.getY();
        double dist = Math.hypot(dx, dy);
        if (dist <= 1e-4 || dist > aggroRadius) {
            return;
        }
        float step = movable.getSpeed() * delta;
        entity.setPosition(
            entity.getX() + (float) (dx / dist) * step,
            entity.getY() + (float) (dy / dist) * step
        );
    }
}