package reneakar.model.entities;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.valueobjects.Position;

public class Player extends Character implements AttackerCharacter, MoveableCharacter {
    private int maxHealth;

    public Player(Position position, int maxHealth, int currentHealth, int agility, int strength) {
        super(position, currentHealth, agility, strength);
        this.maxHealth = maxHealth;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public void setMaxHealth(int newMaxHealth) {
        this.maxHealth = newMaxHealth;
    }

    @Override
    public boolean canAttack(Character target) {
        //надо реализовать
        return false;
    }

    @Override
    public void attack(Character target) {
        //реализовать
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
}
