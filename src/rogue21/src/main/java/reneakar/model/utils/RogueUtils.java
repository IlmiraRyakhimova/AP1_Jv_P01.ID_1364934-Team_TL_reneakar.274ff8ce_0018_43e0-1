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

    // Получаем абсолютные позиции центров секторов
    Position centerA = new Position(
        sectorA.getStart().getX() + sectorA.getWidth() / 2,
        sectorA.getStart().getY() + sectorA.getHeight() / 2
    );
    
    Position centerB = new Position(
        sectorB.getStart().getX() + sectorB.getWidth() / 2,
        sectorB.getStart().getY() + sectorB.getHeight() / 2
    );

    // Вычисляем разницу между центрами
    int deltaX = centerB.getX() - centerA.getX();
    int deltaY = centerB.getY() - centerA.getY();

    // Определяем главное направление (по большей разнице)
    if (Math.abs(deltaX) > Math.abs(deltaY)) {
        // Горизонтальное расположение
        return deltaX > 0 ? WallSide.EAST : WallSide.WEST;
    } else {
        // Вертикальное расположение
        return deltaY > 0 ? WallSide.SOUTH : WallSide.NORTH;
    }
}

  private static Sector findSectorForRoom(List<Sector> sectors, Room room) {
    for (Sector s : sectors) {
      if (s.getRoom() == room) return s;
    }
    return null;
  }
}
