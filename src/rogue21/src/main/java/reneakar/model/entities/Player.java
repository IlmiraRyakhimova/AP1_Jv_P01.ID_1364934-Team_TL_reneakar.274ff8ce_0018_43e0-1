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
    private Backpack backpack;
    private final Weapon currentWeapon;

    public Player(Position position, int maxHealth, int currentHealth, int agility, int strength) {
        super(position, currentHealth, agility, strength);
        this.maxHealth = maxHealth;
        this.currentWeapon = null;
        this.backpack = new Backpack(9);
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int newMaxHealth) {
        this.maxHealth = newMaxHealth;
    }

    public Backpack getBackpack() {
        return backpack;
    }

    public boolean pickItem(Item item) {
        return backpack.addItem(item);
    }

    @Override
    public boolean canAttack(Character target) {
        //надо реализовать
        return false;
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
        return getStrength();
    }

    @Override
    public void attack(Character target) {
        target.setCurrentHealth(target.getCurrentHealth() - calcDamage(target));
    }

    @Override
    public boolean canMove(Position position) {
        //реализовать
        return false;
    }

    @Override
    public void move(Position position) {
        setPosition(position);
    }

    // пустой, не нужен для игрока
    @Override
    public void createMovePattern() {

    }
}
