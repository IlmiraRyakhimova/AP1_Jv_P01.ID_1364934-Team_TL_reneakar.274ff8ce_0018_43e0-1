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
    // Находим секторы для комнат
    Sector sectorA = findSectorForRoom(sectors, roomA);
    Sector sectorB = findSectorForRoom(sectors, roomB);
    
    if (sectorA == null || sectorB == null) {
      return WallSide.NORTH; // fallback
    }

    List<Cell> cellsA = roomA.getCells();
    List<Cell> cellsB = roomB.getCells();

    int minManhattanPath = Integer.MAX_VALUE;
    Position potentialDoorAPosition = roomA.getRelativeTopLeft();

    // Сравниваем стены в АБСОЛЮТНЫХ координатах
    for (Cell cellA : cellsA) {
      if (cellA.getType() != CellType.WALL) continue;
      
      // Преобразуем в абсолютные координаты
      Position absA = new Position(
          sectorA.getStart().getX() + cellA.getPosition().getX(),
          sectorA.getStart().getY() + cellA.getPosition().getY()
      );

      for (Cell cellB : cellsB) {
        if (cellB.getType() != CellType.WALL) continue;
        
        Position absB = new Position(
            sectorB.getStart().getX() + cellB.getPosition().getX(),
            sectorB.getStart().getY() + cellB.getPosition().getY()
        );

        int path = manhattan(absA, absB);
        if (path < minManhattanPath) {
          potentialDoorAPosition = cellA.getPosition(); // сохраняем ОТНОСИТЕЛЬНУЮ позицию
          minManhattanPath = path;
        }
      }
    }

    // Определяем сторону стены по ОТНОСИТЕЛЬНЫМ координатам
    int roomLeft = roomA.getRelativeTopLeft().getX();
    int roomTop = roomA.getRelativeTopLeft().getY();
    int roomRight = roomLeft + roomA.getWidth() - 1;
    int roomBottom = roomTop + roomA.getHeight() - 1;

    if (potentialDoorAPosition.getY() == roomTop) return WallSide.NORTH;
    else if (potentialDoorAPosition.getY() == roomBottom) return WallSide.SOUTH;
    else if (potentialDoorAPosition.getX() == roomLeft) return WallSide.WEST;
    else return WallSide.EAST;
  }

  private static Sector findSectorForRoom(List<Sector> sectors, Room room) {
    for (Sector s : sectors) {
      if (s.getRoom() == room) return s;
    }
    return null;
  }
}
