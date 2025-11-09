package reneakar.model.entities;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

public class Corridor {
  private final List<Cell> cells = new ArrayList<>();

  public Corridor(Position start, Position end) {
    this(start, end, true);
  }

  public Corridor(Position start, Position end, boolean horizontalFirst) {
    createCorridor(start, end, horizontalFirst);
  }

  private void createCorridor(Position start, Position end, boolean horizontalFirst) {
    int x = start.getX();
    int y = start.getY();
    int dx = Integer.compare(end.getX(), x);
    int dy = Integer.compare(end.getY(), y);

    if (horizontalFirst) {
      int pathX = start.getX() - end.getX();

      while (x != end.getX() + pathX / 2) {
        x += dx;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
      while (y != end.getY()) {
        y += dy;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
      while (x != end.getX()) {
        x += dx;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
    } else {
      int pathY = start.getY() - end.getY();

      while (y != end.getY() + pathY / 2) {
        y += dy;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
      while (x != end.getX()) {
        x += dx;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
      while (y != end.getY()) {
        y += dy;
        Position p = new Position(x, y);
        if (!p.equals(start) && !p.equals(end)) {
          cells.add(new Cell(CellType.CORRIDOR, p));
        }
      }
    }
  }

  public List<Cell> getCells() {
    return new ArrayList<>(cells);
  }
}
