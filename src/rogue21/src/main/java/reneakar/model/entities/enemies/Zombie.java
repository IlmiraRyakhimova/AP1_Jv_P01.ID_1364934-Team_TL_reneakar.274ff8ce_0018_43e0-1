package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.enums.CharScale;
import reneakar.model.valueobjects.Position;

public class Zombie extends Enemy implements AttackerCharacter, MoveableCharacter {
    // Зомби (отображение: зеленый z): низкая ловкость; средняя сила, враждебность; высокое здоровье.
    public Zombie(Position position) {
        super(EnemyType.ZOMBIE, position, CharScale.HIGH.getScale(), CharScale.LOW.getScale(), CharScale.MEDIUM.getScale(), CharScale.MEDIUM.getScale());
    }

    @Override
    public boolean canAttack(Character target) {
        return false;
    }

    @Override
    public int calcDamage(Character target) {
        return 0;
    }

    @Override
    public void attack(Character target) {
        target.setCurrentHealth(target.getCurrentHealth() - calcDamage(target));
    }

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
