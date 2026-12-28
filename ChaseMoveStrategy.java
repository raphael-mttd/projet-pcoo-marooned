package fr.uca.marooned.model;

public class ChaseMoveStrategy implements MoveStrategy {
    private Entity target;
    private final float aggroRadius;

    public ChaseMoveStrategy(float aggroRadius) {
        this(null, aggroRadius);
    }

    public ChaseMoveStrategy(Entity target, float aggroRadius) {
        this.target = target;
        this.aggroRadius = Math.max(0f, aggroRadius);
    }

    public void setTarget(Entity target) {
        this.target = target;
    }

    public Entity getTarget() {
        return target;
    }

    public float getAggroRadius() {
        return aggroRadius;
    }

    @Override
    public void updatePosition(Entity entity, float delta) {
        if (target == null || !(entity instanceof Movable movable) || delta <= 0f) {
            return;
        }
        float dx = target.getX() - entity.getX();
        float dy = target.getY() - entity.getY();
        double dist = Math.hypot(dx, dy);
        if (dist <= 1e-4 || dist > aggroRadius) {
            return;
        }
        float step = (float) Math.min(dist, movable.getSpeed() * delta);
        entity.setPosition(
            entity.getX() + (float) (dx / dist) * step,
            entity.getY() + (float) (dy / dist) * step
        );
    }
}