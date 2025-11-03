package reneakar.model.entities.behaviors;

import reneakar.model.valueobjects.Position;

public interface MoveableCharacter {
    boolean canMove(Position position);
    void move(Position position);
}
