package reneakar.model.entities;

import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.enemies.Vampire;
import reneakar.model.entities.items.Item;
import reneakar.model.entities.items.Weapon;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

import java.util.List;

public class Player extends Character implements AttackerCharacter, MoveableCharacter {
    private int maxHealth;
    private final Backpack backpack;
    private Weapon currentWeapon;
    private boolean sleeping = false; // змей-маг может усыпить игрока

    public Player(Position position, int maxHealth, int currentHealth, int agility, int strength) {
        super(position, currentHealth, agility, strength);
        this.maxHealth = maxHealth;
        this.currentWeapon = null;
        this.backpack = new Backpack(9);
    }

    public Weapon getCurrentWeapon() {
        return this.currentWeapon;
    }

    public void setCurrentWeapon(Weapon weapon) {
        this.currentWeapon = weapon;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int newMaxHealth) {
        this.maxHealth = newMaxHealth;
    }

    public Backpack getBackpack() {
        return this.backpack;
    }

    public boolean pickItem(Item item) {
        return this.backpack.addItem(item);
    }

    @Override
    public boolean canAttack(Character target) {
        return this.getPosition().isNeighborsWith(target.getPosition());
    }

    @Override
    public boolean probabilityAttack(Character target) {
        return getAgility() > target.getAgility();
    }

    @Override
    public int calcDamage(Character target) {
        if (((Enemy) target).getType() == EnemyType.VAMPIRE && ((Vampire) target).isFirstAttack()) {
            ((Vampire) target).setFirstAttack();
            return 0;
        }
        if (currentWeapon != null) {
            return getStrength() + currentWeapon.getStrengthBonus();
        }
        return getStrength();
    }

    @Override
    public void attack(Character target) {
        if (canAttack(target)) {
            target.setCurrentHealth(target.getCurrentHealth() - calcDamage(target));
        }
    }

    @Override
    public boolean canMove(List<Cell> cells, Position position) {
        for (Cell cell : cells) {
            if (cell.getPosition().equals(position)) {
                return cell.isPassable();
            }
        }
        return false;
    }

    @Override
    public void move(Position position) {
        setPosition(position);
    }

    @Override
    public void step(List<Cell> cells, Position playerPosition) {
        if (canMove(cells, playerPosition)) {
            move(playerPosition);
        }
    }

    public void sleep() {
        this.sleeping = true;
    }

    public void unsleep() {
        this.sleeping = false;
    }

    public boolean canTakeItem() {
        return backpack.getSize() != backpack.getCapacity();
    }
}
