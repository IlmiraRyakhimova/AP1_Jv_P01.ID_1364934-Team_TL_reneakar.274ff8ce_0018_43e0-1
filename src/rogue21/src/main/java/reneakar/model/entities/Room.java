package reneakar.model.entities;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

public class Room {
  private Position relativeTopLeft;
  private Position absoluteTopLeft;
  private int width;
  private int height;
  private List<Cell> cells;
  private List<Position> doorPositions;

  public Room(Position absoluteTopLeft, Position relativeTopLeft, int width, int height) {
    this.absoluteTopLeft = absoluteTopLeft;
    this.relativeTopLeft = relativeTopLeft;
    this.width = width;
    this.height = height;
    this.cells = new ArrayList<>();
    this.doorPositions = new ArrayList<>();

    createRoom();
  }

  public Position getAbsoluteTopLeft() {
    return absoluteTopLeft;
  }

  public int getWidth() {
    return width;
  }

  public int getHeight() {
    return height;
  }

  public Position getRelativeTopLeft() {
    return relativeTopLeft;
  }

  public void createRoom() {
    for (int x = relativeTopLeft.getX(); x < relativeTopLeft.getX() + width; x++) {
      for (int y = relativeTopLeft.getY(); y < relativeTopLeft.getY() + height; y++) {

        CellType cellType;

        if (x == relativeTopLeft.getX()
            || x == relativeTopLeft.getX() + width - 1
            || y == relativeTopLeft.getY()
            || y == relativeTopLeft.getY() + height - 1) {
          cellType = CellType.WALL;
        } else {
          cellType = CellType.FLOOR;
        }

        cells.add(new Cell(cellType, new Position(x, y)));
      }
    }
  }

  public List<Cell> getCells() {
    return new ArrayList<>(cells);
  }

  public List<Position> getDoorPositions() {
    return new ArrayList<>(doorPositions);
  }

  public Position getCenter() {
    return new Position(relativeTopLeft.getX() + width / 2, relativeTopLeft.getY() + height / 2);
  }

  public boolean containsPosition(Position position) {
    return position.getX() >= relativeTopLeft.getX()
        && position.getX() < relativeTopLeft.getX() + width
        && position.getY() >= relativeTopLeft.getY()
        && position.getY() < relativeTopLeft.getY() + height;
  }

  public boolean isOnBorder(Position position) {
    if (!containsPosition(position)) return false;
    int left = relativeTopLeft.getX();
    int top = relativeTopLeft.getY();
    int right = left + width - 1;
    int bottom = top + height - 1;
    return position.getX() == left
        || position.getX() == right
        || position.getY() == top
        || position.getY() == bottom;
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
