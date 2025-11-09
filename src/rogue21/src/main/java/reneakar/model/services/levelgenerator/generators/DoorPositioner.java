package reneakar.model.services.levelgenerator.generators;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.enums.WallSide;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.valueobjects.Position;
import reneakar.model.valueobjects.RoomConnection;

public class DoorPositioner {

  public List<RoomConnection> placeDoors(List<Sector> sectors, RoomConnector connector) {
    List<Room> rooms = new ArrayList<>();
    for (Sector s : sectors) {
      if (s.getRoom() != null) rooms.add(s.getRoom());
    }

    List<RoomConnection> connections = connector.generateConnections(rooms);

    for (RoomConnection c : connections) {
      // Стороны стен по направлению к парной комнате
      WallSide sideA = getDoorWallSide(sectors, c.roomA(), c.roomB());
      WallSide sideB = sideA.opposition();

      // Локальные позиции дверей (в координатах Room)
      Position doorA = getDoorPosition(c.roomA(), sideA);
      Position doorB = getDoorPosition(c.roomB(), sideB);

      // Ставим двери на границе (Room сам пометит клетку DOOR)
      c.roomA().addDoor(doorA);
      c.roomB().addDoor(doorB);
    }
    return connections;
  }

  // Выбор стены по направлению от центра A к центру B (в абсолютных координатах)
  private WallSide getDoorWallSide(List<Sector> sectors, Room roomA, Room roomB) {
    Position ca = getRoomAbsoluteCenter(sectors, roomA);
    Position cb = getRoomAbsoluteCenter(sectors, roomB);
    int dx = cb.getX() - ca.getX();
    int dy = cb.getY() - ca.getY();
    if (Math.abs(dx) > Math.abs(dy)) {
      return dx < 0 ? WallSide.WEST : WallSide.EAST;
    } else {
      return dy < 0 ? WallSide.NORTH : WallSide.SOUTH;
    }
  }

  // Локальная позиция двери на выбранной стене (избегаем углов)
  private Position getDoorPosition(Room room, WallSide side) {
    int left = room.getRelativeTopLeft().getX();
    int top = room.getRelativeTopLeft().getY();
    int right = left + room.getWidth() - 1;
    int bottom = top + room.getHeight() - 1;

    int midX = left + room.getWidth() / 2;
    int midY = top + room.getHeight() / 2;

    int safeLeft = room.getWidth() >= 3 ? left + 1 : left;
    int safeRight = room.getWidth() >= 3 ? right - 1 : right;
    int safeTop = room.getHeight() >= 3 ? top + 1 : top;
    int safeBottom = room.getHeight() >= 3 ? bottom - 1 : bottom;

    return switch (side) {
      case WEST -> new Position(left, clamp(midY, safeTop, safeBottom));
      case EAST -> new Position(right, clamp(midY, safeTop, safeBottom));
      case NORTH -> new Position(clamp(midX, safeLeft, safeRight), top);
      case SOUTH -> new Position(clamp(midX, safeLeft, safeRight), bottom);
    };
  }

  private Position getRoomAbsoluteCenter(List<Sector> sectors, Room room) {
    Sector s = findSectorForRoom(sectors, room);
    Position cLocal = room.getCenter();
    if (s == null) return cLocal;
    return new Position(s.getStart().getX() + cLocal.getX(), s.getStart().getY() + cLocal.getY());
  }

  private Sector findSectorForRoom(List<Sector> sectors, Room room) {
    for (Sector s : sectors) if (s.getRoom() == room) return s;
    return null;
  }

  private int clamp(int v, int a, int b) {
    if (a > b) return v;
    return Math.max(a, Math.min(v, b));
  }
}
