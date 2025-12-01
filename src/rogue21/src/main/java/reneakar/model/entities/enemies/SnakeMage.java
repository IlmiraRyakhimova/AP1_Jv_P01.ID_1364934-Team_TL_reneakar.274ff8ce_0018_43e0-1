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

public class SnakeMage extends Enemy implements AttackerCharacter, MoveableCharacter {

    public SnakeMage(Position position) {
        super(EnemyType.SNAKEMAGE, position, CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale(), CharScale.HIGH.getScale());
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
        target.setCurrentHealth(max(0, target.getCurrentHealth() - calcDamage(target)));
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
    public Position checkNewDirections(List<Cell> cells, Directions newDirection1, Directions newDirection2) {
        Position newPosition = newDirection1.move(this.getPosition());
        if (canMove(cells, newPosition)) {
            this.setDirection(newDirection1);
            return newPosition;
        }
        if (newDirection2 == null) {
            return null;
        }
        newPosition = newDirection2.move(this.getPosition());
        if (canMove(cells, newPosition)) {
            this.setDirection(newDirection2);
            return newPosition;
        }
        return this.getPosition();
    }

    @Override
    public Position followPattern(List<Cell> cells) {
        switch (this.getDirection()) {
            case Directions.LEFT_UP: {
                return checkNewDirections(cells, Directions.RIGHT_UP, Directions.LEFT_DOWN);
            }
            case Directions.RIGHT_UP: {
                return checkNewDirections(cells, Directions.LEFT_UP, Directions.RIGHT_DOWN);
            }
            case Directions.RIGHT_DOWN: {
                return checkNewDirections(cells, Directions.LEFT_DOWN, Directions.RIGHT_UP);
            }
            case Directions.LEFT_DOWN: {
                return checkNewDirections(cells, Directions.RIGHT_DOWN, Directions.LEFT_UP);
            }
            case Directions.CURRENT: {
                for (Directions curDirection : Directions.values()) {
                    Position newPosition = checkNewDirections(cells, curDirection, null);
                    if (newPosition != null) {
                        return newPosition;
                    }
                }
            }
        }
        return this.getPosition();
    }

    public void putPlayerToSleep(Player player) {
        player.sleep();
    }
}
