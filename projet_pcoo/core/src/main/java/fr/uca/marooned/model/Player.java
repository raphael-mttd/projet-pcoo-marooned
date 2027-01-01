package fr.uca.marooned.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class Player extends Entity implements Movable, Damageable {
    public static final String COCONUT_ITEM_ID = "coconut";
    public static final int COCONUT_HEAL_AMOUNT = 25;

    public static final String CUTLASS_ITEM_ID = "cutlass";
    public static final int BASE_ATTACK_DAMAGE = 10;
    public static final int CUTLASS_DAMAGE_BONUS = 15;
    public static final float ATTACK_RANGE = 48f;

    private final int maxHp;
    private int hp;
    private float speed;
    private MoveStrategy moveStrategy;
    private final Map<String, Integer> inventory = new HashMap<>();
    // Effets des objets : ces valeurs par défaut sont remplacées par celles de items.json
    private int coconutHealAmount = COCONUT_HEAL_AMOUNT;
    private int cutlassDamageBonus = CUTLASS_DAMAGE_BONUS;
    private float attackRange = ATTACK_RANGE;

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

    /**
     * Consomme un objet de l'inventaire et applique son effet.
     * @return true si l'objet a été consommé.
     */
    public boolean useItem(String itemId) {
        if (!isAlive() || itemId == null || itemId.isBlank()) {
            return false;
        }
        if (COCONUT_ITEM_ID.equalsIgnoreCase(itemId)) {
            if (hp >= maxHp || !removeItem(COCONUT_ITEM_ID, 1)) {
                return false;
            }
            heal(coconutHealAmount);
            return true;
        }
        return false;
    }

    /**
     * Règle les effets des objets, d'après items.json.
     * @param coconutHealAmount points de vie rendus par une noix de coco
     * @param cutlassDamageBonus dégâts ajoutés par le coutelas
     * @param attackRange portée des coups, en pixels
     */
    public void setItemEffects(int coconutHealAmount, int cutlassDamageBonus, float attackRange) {
        this.coconutHealAmount = Math.max(0, coconutHealAmount);
        this.cutlassDamageBonus = Math.max(0, cutlassDamageBonus);
        this.attackRange = Math.max(0f, attackRange);
    }

    /**
     * Calcule les dégâts d'attaque d'Edward (base + bonus coutelas si possédé).
     */
    public int getAttackDamage() {
        int damage = BASE_ATTACK_DAMAGE;
        if (hasItem(CUTLASS_ITEM_ID)) {
            damage += cutlassDamageBonus;
        }
        return damage;
    }

    public float getAttackRange() {
        return attackRange;
    }

    /**
     * Tente d'attaquer une cible si elle est vivante et dans la portée d'attaque.
     * @return dégâts infligés (0 si hors portée ou invalide).
     */
    public int attack(Entity target) {
        if (!isAlive() || !(target instanceof Damageable damageable) || !damageable.isAlive()) {
            return 0;
        }
        if (distanceToCenter(target) > attackRange) {
            return 0;
        }
        int damage = getAttackDamage();
        damageable.takeDamage(damage);
        return damage;
    }

    private float distanceToCenter(Entity target) {
        float myCenterX = getX() + getWidth() * 0.5f;
        float myCenterY = getY() + getHeight() * 0.5f;
        float targetCenterX = target.getX() + target.getWidth() * 0.5f;
        float targetCenterY = target.getY() + target.getHeight() * 0.5f;
        return (float) Math.hypot(targetCenterX - myCenterX, targetCenterY - myCenterY);
    }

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