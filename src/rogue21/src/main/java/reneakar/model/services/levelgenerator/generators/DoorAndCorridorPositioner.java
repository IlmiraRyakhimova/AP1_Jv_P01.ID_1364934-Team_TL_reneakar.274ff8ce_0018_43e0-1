package reneakar.model.services.levelgenerator.generators;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.Corridor;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.enums.WallSide;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.valueobjects.Position;
import reneakar.model.valueobjects.RoomConnection;

public class DoorAndCorridorPositioner {

  public void placeDoorsAndCorridors(
      List<Sector> sectors, List<Corridor> corridors, RoomConnector connector) {
    List<Room> rooms = new ArrayList<>();
    for (Sector s : sectors) rooms.add(s.getRoom());

    List<RoomConnection> connections = connector.generateConnections(rooms);

    for (RoomConnection c : connections) {
      Position doorA = findDoorPosition(sectors, c.roomA(), c.roomB());
      Position doorB = findDoorPosition(sectors, c.roomB(), c.roomA());

      c.roomA().addDoor(doorA);
      c.roomB().addDoor(doorB);

      Position absoluteDoorA =
          new Position(
              c.roomA().getAbsoluteTopLeft().getX() + doorA.getX(),
              c.roomA().getAbsoluteTopLeft().getY() + doorA.getY());
      Position absoluteDoorB =
          new Position(
              c.roomB().getAbsoluteTopLeft().getX() + doorB.getX(),
              c.roomB().getAbsoluteTopLeft().getY() + doorB.getY());

      corridors.add(new Corridor(absoluteDoorA, absoluteDoorB));
    }
  }

  private Position findDoorPosition(List<Sector> sectors, Room roomA, Room roomB) {
    WallSide side = getDoorWallSide(sectors, roomA, roomB);
    return getDoorPosition(roomA, side);
  }

  private WallSide getDoorWallSide(List<Sector> sectors, Room roomA, Room roomB) {
    Sector sectorA = findSectorForRoom(sectors, roomA);
    Sector sectorB = findSectorForRoom(sectors, roomB);

    Position ca = getRoomAbsoluteCenter(sectors, roomA);
    Position cb = getRoomAbsoluteCenter(sectors, roomB);
    int dx = cb.getX() - ca.getX();
    int dy = cb.getY() - ca.getY();

    assert sectorA != null;
    assert sectorB != null;

    if (sectorA.getStart().getY() - sectorB.getStart().getY() != 0) {
      return dy < 0 ? WallSide.NORTH : WallSide.SOUTH;
    } else {
      return dx < 0 ? WallSide.WEST : WallSide.EAST;
    }
  }

  // Возвращает ЛОКАЛЬНУЮ позицию двери в координатах комнаты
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

  // Абсолютный центр комнаты: сектор.start + локальный центр
  private Position getRoomAbsoluteCenter(List<Sector> sectors, Room room) {
    Sector sector = findSectorForRoom(sectors, room);
    Position cLocal = room.getCenter();
    if (sector == null) return cLocal;
    return new Position(
        sector.getStart().getX() + cLocal.getX(), sector.getStart().getY() + cLocal.getY());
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
