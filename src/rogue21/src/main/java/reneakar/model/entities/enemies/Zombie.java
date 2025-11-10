package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.enums.CharScale;
import reneakar.model.valueobjects.Position;

import static java.lang.Math.max;

//  TODO: патерн преследования?
//      Из-за высокой враждебности замечает игрока с большого расстояния.

public class Zombie extends Enemy implements AttackerCharacter, MoveableCharacter {
    // Зомби (отображение: зеленый z): низкая ловкость; средняя сила, враждебность; высокое здоровье.
    public Zombie(Position position) {
        super(EnemyType.ZOMBIE, position, CharScale.HIGH.getScale(), CharScale.LOW.getScale(), CharScale.MEDIUM.getScale(), CharScale.MEDIUM.getScale());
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

    // TODO: работа с координатамми?
    @Override
    public boolean canMove(Position position) {
        return false;
    }

    @Override
    public void move(Position position) {
        setPosition(position);
    }

    /*
       Паттерн: выбирается рандомное направление движения,
       в том числе и отсутствие изменения позиции (направление CURRENT)
     */
    @Override
    public void createMovePattern() {
        for (int i = 0; i < MAX_MOVEMENTS; ++i) {
            Directions direction = Directions.getRandom();
            Position newPosition = direction.move(getPosition());
            if (canMove(newPosition)) {
                move(newPosition);
            }
        }
    }
}
