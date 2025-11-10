package reneakar.model.utils;

import java.util.List;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.enums.CellType;
import reneakar.model.enums.WallSide;
import reneakar.model.valueobjects.Position;

public class RogueUtils {
  private RogueUtils() {}

  public static int manhattan(Position a, Position b) {
    return Math.abs(a.getX() - b.getX()) + Math.abs(a.getY() - b.getY());
  }

  public static WallSide getDoorWallSide(List<Sector> sectors, Room roomA, Room roomB) {
    List<Cell> cellsA = roomA.getCells();
    List<Cell> cellsB = roomB.getCells();

    int minManhattanPath = Integer.MAX_VALUE;
    Position potentialDoorAPosition =
        new Position(roomA.getAbsoluteTopLeft().getX(), roomA.getAbsoluteTopLeft().getY());

    for (Cell cellA : cellsA) {
      for (Cell cellB : cellsB) {
        if (cellA.getType() == CellType.WALL && cellB.getType() == CellType.WALL) {
          int path = manhattan(cellA.getPosition(), cellB.getPosition());
          if (path < minManhattanPath) {
            potentialDoorAPosition = cellA.getPosition();
            minManhattanPath = path;
          }
        }
      }
    }

    if (potentialDoorAPosition.getY() == roomA.getAbsoluteTopLeft().getY()) return WallSide.NORTH;
    else if (potentialDoorAPosition.getY() == roomA.getAbsoluteTopLeft().getY() + roomA.getHeight() - 1)
      return WallSide.SOUTH;
    else if (potentialDoorAPosition.getX() == roomA.getAbsoluteTopLeft().getX())
      return WallSide.WEST;
    else return WallSide.EAST;
  }
}
