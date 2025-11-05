package reneakar.model.entities;

import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.enemies.Vampire;
import reneakar.model.entities.items.Item;
import reneakar.model.entities.items.Weapon;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

public class Player extends Character implements AttackerCharacter, MoveableCharacter {
    private int maxHealth;
    private final Backpack backpack;

    public Player(Position position, int maxHealth, int currentHealth, int agility, int strength) {
        super(position, currentHealth, agility, strength);
        this.maxHealth = maxHealth;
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


    // для вампира первая атака всегда идет мимо
    @Override
    public int calcDamage(Character target) {
        return calcDamageEnemy((Enemy) target);
    }

    public int calcDamageEnemy(Enemy target) {
        switch (target.getType()) {
            case EnemyType.VAMPIRE:
            case EnemyType.ZOMBIE:
            case EnemyType.SNAKEMAGE:
            case EnemyType.OGRE:
            case EnemyType.GHOST:
            default:
                break;
        }
        return 0;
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
        //реализовать
    }

    // пустой, не нужен для игрока
    @Override
    public void createMovePattern() {

    }
}
