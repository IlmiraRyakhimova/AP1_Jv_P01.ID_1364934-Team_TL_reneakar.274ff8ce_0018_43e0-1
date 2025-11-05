package reneakar.model.entities.enemies;
import reneakar.model.entities.Character;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

public class Vampire extends Enemy implements AttackerCharacter, MoveableCharacter {

    public Vampire(Position position) {
        super(EnemyType.VAMPIRE, position, 25, 8, 5, 60);
    }

    @Override
    public boolean canAttack(reneakar.model.entities.Character target) {
        return false;
    }

    @Override
    public void attack(reneakar.model.entities.Character target) {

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
            move(newPosition);
        }
    }
}
