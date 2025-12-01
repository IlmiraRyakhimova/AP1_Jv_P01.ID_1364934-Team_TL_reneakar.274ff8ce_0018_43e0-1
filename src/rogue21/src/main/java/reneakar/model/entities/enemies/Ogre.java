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

// TODO: патерн преследования

public class Ogre extends Enemy implements AttackerCharacter, MoveableCharacter {
    private boolean evenAttack = true;

    public Ogre(Position position) {
        super(EnemyType.OGRE, position, CharScale.HIGH.getScale(), CharScale.LOW.getScale(), CharScale.HIGH.getScale(), CharScale.MEDIUM.getScale());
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

    // TODO: огр двигается на 2 клетки вперед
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
        return path.get(2).getPosition();
    }

    @Override
    public Position followPattern(List<Cell> cells) {
        Directions newDirection = Directions.getRandom();
        Position newPosition = newDirection.move(newDirection.move(getPosition()));
        if (canMove(cells, newPosition)) {
            this.setDirection(newDirection);
            return newPosition;
        }
        return this.getPosition();
    }

    public boolean isEvenAttack() {
        return evenAttack;
    }

    public void setEvenAttack(boolean evenAttack) {
        this.evenAttack = evenAttack;
    }
}
