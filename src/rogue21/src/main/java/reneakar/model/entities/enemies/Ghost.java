package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

public class Ghost extends Enemy implements AttackerCharacter, MoveableCharacter {

    public Ghost(Position position) {
        // например
        super(EnemyType.GHOST, position, 25, 8, 5, 60);
    }

    @Override
    public boolean canAttack(Character target) {
        return false;
    }

    @Override
    public boolean probabilityAttack(Character character) {
        return false;
    }

    @Override
    public int calcDamage(Character target) {
        return 0;
    }

    @Override
    public void attack(Character target) {

    }

    @Override
    public boolean canMove(Position position) {
        return false;
    }

    @Override
    public void move(Position position) {

    }

    @Override
    public void createMovePattern() {

    }
}
