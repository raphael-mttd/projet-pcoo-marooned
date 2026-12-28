package fr.uca.marooned.model;

import java.util.Objects;

public class Monster extends Entity implements Movable, Damageable {
    private final String monsterType;
    private final int maxHp;
    private int hp;
    private float speed;
    private final int damage;
    private MoveStrategy moveStrategy;
    private float patrolRadius = 64f;
    private float aggroRadius = 128f;
    private String requiredWeaponId; // null ou vide = vulnérable à toutes les attaques

    public Monster(String id, String monsterType, float x, float y, float width, float height,
                   int maxHp, float speed, int damage, MoveStrategy moveStrategy) {
        this(id, monsterType, x, y, width, height, maxHp, speed, damage, moveStrategy, null);
    }

    public Monster(String id, String monsterType, float x, float y, float width, float height,
                   int maxHp, float speed, int damage, MoveStrategy moveStrategy,
                   String requiredWeaponId) {
        super(id, "Monster", x, y, width, height);
        this.monsterType = Objects.requireNonNull(monsterType, "monsterType requis");
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.speed = Math.max(0f, speed);
        this.damage = Math.max(0, damage);
        this.moveStrategy = moveStrategy;
        setRequiredWeaponId(requiredWeaponId);
    }

    @Override
    public void update(float delta) {
        if (isAlive() && moveStrategy != null) {
            moveStrategy.updatePosition(this, delta);
        }
    }

    @Override
    public void move(float dx, float dy) {
        setPosition(getX() + dx, getY() + dy);
    }

    @Override
    public float getSpeed() { return speed; }

    @Override
    public void setSpeed(float speed) { this.speed = Math.max(0f, speed); }

    @Override
    public MoveStrategy getMoveStrategy() { return moveStrategy; }

    @Override
    public void setMoveStrategy(MoveStrategy strategy) { this.moveStrategy = strategy; }

    @Override
    public void takeDamage(int amount) {
        if (amount > 0) {
            hp = Math.max(0, hp - amount);
        }
    }

    @Override
    public void heal(int amount) {
        if (amount > 0 && isAlive()) {
            hp = Math.min(maxHp, hp + amount);
        }
    }

    @Override
    public int getHp() { return hp; }

    @Override
    public int getMaxHp() { return maxHp; }

    @Override
    public boolean isAlive() { return hp > 0; }

    public String getMonsterType() { return monsterType; }
    public int getDamage() { return damage; }
    public float getPatrolRadius() { return patrolRadius; }
    public void setPatrolRadius(float patrolRadius) { this.patrolRadius = Math.max(0f, patrolRadius); }
    public float getAggroRadius() { return aggroRadius; }
    public void setAggroRadius(float aggroRadius) { this.aggroRadius = Math.max(0f, aggroRadius); }

    public String getRequiredWeaponId() { return requiredWeaponId; }

    public void setRequiredWeaponId(String requiredWeaponId) {
        if (requiredWeaponId == null || requiredWeaponId.isBlank()) {
            this.requiredWeaponId = null;
        } else {
            this.requiredWeaponId = requiredWeaponId.trim();
        }
    }

    public boolean canBeDamagedBy(String weaponId) {
        if (requiredWeaponId == null) {
            return true;
        }
        return requiredWeaponId.equals(weaponId);
    }
}