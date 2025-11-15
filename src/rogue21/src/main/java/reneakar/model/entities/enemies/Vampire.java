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

// TODO: патерн преследования?

public class Vampire extends Enemy implements AttackerCharacter, MoveableCharacter {
    private boolean firstAttack = true;

    //Вампир (отображение: красная v): высокая ловкость, враждебность и здоровье; средняя сила. Отнимает некоторое количество максимального уровня здоровья игроку при успешной атаке.
    public Vampire(Position position) {
        super(EnemyType.VAMPIRE, position, CharScale.HIGH.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale());
    }

    @Override
    public boolean canAttack(reneakar.model.entities.Character target) {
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
        ((Player) target).setMaxHealth(max(0, ((Player) target).getMaxHealth() - calcDamage(target)));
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
        Паттерн: U -> R -> D -> L -> U и т.д. по кругу
        Если не получается сдвинуть, то просто меняем направление
        (по паттерну)
    */
    @Override
    public void createMovePattern() {
        Directions direction = Directions.UP;
        for (int i = 0; i < MAX_MOVEMENTS; ++i) {
            Position newPosition = direction.move(getPosition());
            while (!canMove(newPosition)) {
                switch (direction) {
                    case Directions.UP -> direction = Directions.RIGHT;
                    case Directions.RIGHT -> direction = Directions.DOWN;
                    case Directions.DOWN -> direction = Directions.LEFT;
                    case Directions.LEFT -> direction = Directions.UP;
                }
                newPosition = direction.move(getPosition());
            }
            if (canMove(newPosition)) {
                move(newPosition);
            }
        }
    }

    public boolean isFirstAttack() {
        return firstAttack;
    }

    public void setFirstAttack() {
        this.firstAttack = false;
    }

    public void setFirstAttack(boolean firstAttack) {
        this.firstAttack = firstAttack;
    }
}
