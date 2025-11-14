package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.CharScale;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

import static java.lang.Math.max;

public class SnakeMage extends Enemy implements AttackerCharacter, MoveableCharacter {

    public SnakeMage(Position position) {
        super(EnemyType.SNAKEMAGE, position, CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale());
    }

    @Override
    public boolean canAttack(Character target) {
        int subX = target.getPosition().getX() - getPosition().getX();
        int subY = target.getPosition().getY() - getPosition().getY();
        return -1 <= subX && subX <= 1 && -1 <= subY && subY <= 1;
    }

    @Override
    public boolean probabilityAttack(Character target) {
        return getAgility() > target.getAgility();
    }

    @Override
    public int calcDamage(Character target) {
        return probabilityAttack(target) ? getStrength() : 0;
    }

    @Override
    public void attack(Character target) {
        target.setCurrentHealth(max(0, target.getCurrentHealth() - calcDamage(target)));
    }

    @Override
    public boolean canMove(Position position) {
        return false;
    }

    @Override
    public void move(Position position) {
        setPosition(position);
    }

    @Override
    public void createMovePattern() {

    }
}
