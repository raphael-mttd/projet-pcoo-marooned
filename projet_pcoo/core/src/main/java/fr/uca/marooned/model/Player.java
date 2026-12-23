package fr.uca.marooned.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Player extends Entity implements Movable, Damageable {
    private final int maxHp;
    private int hp;
    private float speed;
    private MoveStrategy moveStrategy;
    private final Map<String, Integer> inventory = new HashMap<>();

    public Player(String id, float x, float y, float width, float height, int maxHp, float speed) {
        super(id, "PlayerSpawn", x, y, width, height);
        this.maxHp = Math.max(1, maxHp);
        this.hp = this.maxHp;
        this.speed = Math.max(0f, speed);
    }

    @Override
    public void update(float delta) {
        if (!isAlive()) {
            return;
        }
        if (moveStrategy != null) {
            moveStrategy.updatePosition(this, delta);
        }
    }

    @Override
    public void move(float dx, float dy) {
        if (!isAlive()) {
            return;
        }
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

    public void addItem(String itemId, int quantity) {
        if (itemId == null || itemId.isBlank() || quantity <= 0) {
            throw new IllegalArgumentException("itemId ou quantité invalide");
        }
        inventory.merge(itemId, quantity, Integer::sum);
    }

    public boolean hasItem(String itemId) {
        return getItemQuantity(itemId) > 0;
    }

    public boolean removeItem(String itemId, int quantity) {
        if (quantity <= 0 || getItemQuantity(itemId) < quantity) {
            return false;
        }
        int next = inventory.get(itemId) - quantity;
        if (next == 0) {
            inventory.remove(itemId);
        } else {
            inventory.put(itemId, next);
        }
        return true;
    }

    public int getItemQuantity(String itemId) {
        return inventory.getOrDefault(itemId, 0);
    }

    public Map<String, Integer> getInventorySnapshot() {
        return Collections.unmodifiableMap(inventory);
    }
}