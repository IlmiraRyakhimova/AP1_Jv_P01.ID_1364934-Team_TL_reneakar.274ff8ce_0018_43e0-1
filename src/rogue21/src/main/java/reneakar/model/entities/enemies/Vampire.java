package reneakar.model.entities.enemies;

import reneakar.model.entities.Cell;
import reneakar.model.entities.Character;
import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.AttackerCharacter;
import reneakar.model.entities.behaviors.MoveableCharacter;
import reneakar.model.entities.enemies.algorithms.Graph;
import reneakar.model.enums.CharScale;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

import java.util.List;

import static java.lang.Math.max;

// TODO: патерн преследования?

public class Vampire extends Enemy implements AttackerCharacter, MoveableCharacter {
    private boolean firstAttack = true;

    //Вампир (отображение: красная v): высокая ловкость, враждебность и здоровье; средняя сила. Отнимает некоторое количество максимального уровня здоровья игроку при успешной атаке.
    public Vampire(Position position) {
        super(EnemyType.VAMPIRE, position, CharScale.HIGH.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale());
    }

    @Override
    public boolean canAttack(Character target) {
        return this.getPosition().isNeighborsWith(target.getPosition());
    }

    @Override
    public boolean probabilityAttack(Character target) {
        return getAgility() >= target.getAgility();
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
    public boolean canMove(List<Cell> cells, Position position) {
        for (Cell cell : cells) {
            if (cell.getPosition().equals(position)) {
                return cell.isPassable();
            }
        }
        return false;
    }

    @Override
    public void move(Position position) {
        setPosition(position);
    }

    @Override
    public Position step(List<Cell> cells, Position playerPosition) {
        Position newPosition;
        if (!this.isChasingPlayer()) {
            newPosition = followPattern(cells);
        } else {
            newPosition = chasingPlayer(cells, playerPosition);
            if (newPosition == null) {
                newPosition = this.getPosition();
            }
        }
        return newPosition;
    }

    /*
    Когда начинается преследование игрока,
    все монстры двигаются по одному паттерну,
    кратчайшим путем по соседним клеткам в сторону игрока.
     */

    @Override
    public Position chasingPlayer(List<Cell> cells, Position playerPosition) {
        Graph cellsGraph = new Graph(cells);
        Cell playerCell = null, thisCell = null;
        for (Cell cell : cells) {
            if (cell.getPosition().equals(playerPosition)) {
                playerCell = cell;
            }
            if (cell.getPosition().equals(this.getPosition())) {
                thisCell = cell;
            }
        }

        List<Cell> path = cellsGraph.getPath(thisCell, playerCell);
        return path.get(1).getPosition();
    }
    /*
        Паттерн: U -> R -> D -> L -> U и т.д. по кругу
        Если не получается сдвинуть, то просто меняем направление
        (по паттерну)
    */
    @Override
    public Position followPattern(List<Cell> cells) {
        Position newPosition = null;
        Directions newDirection = this.getDirection();
        for (int i = 0; i < 4; ++i) {
            switch (newDirection) {
                case Directions.UP -> newDirection = Directions.RIGHT;
                case Directions.RIGHT -> newDirection = Directions.DOWN;
                case Directions.DOWN -> newDirection = Directions.LEFT;
                case Directions.LEFT -> newDirection = Directions.UP;
            }
            newPosition = newDirection.move(getPosition());
            if (!canMove(cells, newPosition)) {
                break;
            }
        }
        if (canMove(cells, newPosition)) {
            this.setDirection(newDirection);
            return newPosition;
        }
        return this.getPosition();
    }

    public boolean isFirstAttack() {
        return firstAttack;
    }

    public void setFirstAttack() {
        this.firstAttack = false;
    }
}
