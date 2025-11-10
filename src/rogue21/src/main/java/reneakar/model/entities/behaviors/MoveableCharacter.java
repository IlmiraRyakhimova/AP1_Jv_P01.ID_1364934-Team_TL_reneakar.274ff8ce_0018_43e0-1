package reneakar.model.entities.behaviors;

import reneakar.model.valueobjects.Position;

public interface MoveableCharacter {
    // TODO: кажется здесь нужны размеры комнаты
    boolean canMove(Position position);
    void move(Position position);
    // только для монстров
    // TODO: возможно стоит сделать отдельный интерфейс movements pattern
    // TODO: может быть стоит заранее создавать паттерн и возвращать его ввиде List
    void createMovePattern();
}
