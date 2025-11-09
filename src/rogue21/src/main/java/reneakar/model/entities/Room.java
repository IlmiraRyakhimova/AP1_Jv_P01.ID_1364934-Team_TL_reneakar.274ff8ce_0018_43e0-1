package reneakar.model.entities;

import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private Position topLeft;
    private int width;
    private int height;
    private List<Cell> cells;
    private List<Position> doorPositions;

    public Room (Position topLeft, int width, int height) {
        this.topLeft = topLeft;
        this.width = width;
        this.height = height;
        this.cells = new ArrayList<>();
        this.doorPositions = new ArrayList<>();

        createRoom();
    }

    public void createRoom() {
        for (int x = topLeft.getX(); x < topLeft.getX() + width; x++) {
            for (int y = topLeft.getY(); y < topLeft.getY() + height; y++) {

                CellType cellType;

                if (x == topLeft.getX() || x == topLeft.getX() + width - 1 || y == topLeft.getY() || y == topLeft.getY() + height - 1) {
                    cellType = CellType.WALL;
                } else {
                    cellType = CellType.ROOMFLOOR;
                }

                cells.add(new Cell(cellType, new Position(x, y)));
            }
        }
    }

    public List<Cell> getCells() {
        return  new ArrayList<>(cells);
    }

    public Position getTopLeft() {
        return topLeft;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public List<Position> getDoorPositions() {
        return new ArrayList<>(doorPositions);
    }

    public Position getCenter() {
        return new Position(topLeft.getX() + width / 2, topLeft.getY() + height / 2);
    }

    public boolean containsPosition(Position position) {
        return position.getX() >= topLeft.getX() &&
                position.getX() < topLeft.getX() + width &&
                position.getY() >= topLeft.getY() &&
                position.getY() < topLeft.getY() + height;
    }

    public boolean isOnBorder(Position position) {
        return position.getX() == topLeft.getX() ||
                position.getX() == topLeft.getX() + width - 1 ||
                position.getY() == topLeft.getY() ||
                position.getY() == topLeft.getY() + height - 1;
    }

    public void addDoor(Position doorPosition) {
        if (isOnBorder(doorPosition)) {
            doorPositions.add(doorPosition);
        }

        for (Cell cell : cells) {
            if (cell.getPosition().equals(doorPosition)) {
                cell.setType(CellType.DOOR);
            }
        }
    }
}
