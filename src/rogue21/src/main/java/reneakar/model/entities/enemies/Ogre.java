package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.CharScale;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

import static java.lang.Math.max;

// TODO: патерн преследования

public class Ogre extends Enemy implements AttackerCharacter, MoveableCharacter {
    private boolean evenAttack = true;

    public Ogre(Position position) {
        super(EnemyType.OGRE, position, CharScale.HIGH.getScale(), CharScale.LOW.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale());
    }

    @Override
    public boolean canAttack(Character target) {
        int subX = target.getPosition().getX() - getPosition().getX();
        int subY = target.getPosition().getY() - getPosition().getY();
        return this.isEvenAttack() && -1 <= subX && subX <= 1 && -1 <= subY && subY <= 1;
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
        ((Player) target).setMaxHealth(max(0, ((Player) target).getMaxHealth() - calcDamage(target)));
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
        for (int i = 0; i < MAX_MOVEMENTS; ++i) {
            Directions direction = Directions.getRandom();
            // огр ходит на 2 клетки вперед
            Position newPosition = direction.move(direction.move(getPosition()));
            if (canMove(newPosition)) {
                move(newPosition);
            }
        }
    }

    public boolean isEvenAttack() {
        return evenAttack;
    }

    public void setEvenAttack(boolean evenAttack) {
        this.evenAttack = evenAttack;
    }
}
