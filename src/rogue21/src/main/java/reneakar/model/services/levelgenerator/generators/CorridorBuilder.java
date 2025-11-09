package reneakar.model.services.levelgenerator.generators;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.Corridor;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.enums.WallSide;
import reneakar.model.valueobjects.Position;
import reneakar.model.valueobjects.RoomConnection;

public class CorridorBuilder {

  public List<Corridor> buildCorridors(List<Sector> sectors, List<RoomConnection> connections) {
    List<Corridor> result = new ArrayList<>();
    for (RoomConnection c : connections) {
      WallSide sideA = getDoorWallSide(sectors, c.roomA(), c.roomB());
      WallSide sideB = opposite(sideA);

      Position localDoorA = pickDoorOnSideOrCompute(c.roomA(), sideA);
      Position localDoorB = pickDoorOnSideOrCompute(c.roomB(), sideB);

      Position absDoorA = toAbsolute(sectors, c.roomA(), localDoorA);
      Position absDoorB = toAbsolute(sectors, c.roomB(), localDoorB);

      // 2) порядок поворота: если дверь слева/справа — сначала по X, если сверху/снизу — сначала по
      // Y
      boolean horizontalFirst = (sideA == WallSide.WEST || sideA == WallSide.EAST);

      result.add(new Corridor(absDoorA, absDoorB, horizontalFirst));
    }
    return result;
  }

  private WallSide getDoorWallSide(List<Sector> sectors, Room roomA, Room roomB) {
    Position ca = roomCenterAbs(sectors, roomA);
    Position cb = roomCenterAbs(sectors, roomB);
    int dx = cb.getX() - ca.getX();
    int dy = cb.getY() - ca.getY();
    if (Math.abs(dx) >= Math.abs(dy)) {
      return dx < 0 ? WallSide.WEST : WallSide.EAST;
    } else {
      return dy < 0 ? WallSide.NORTH : WallSide.SOUTH;
    }
  }

  private WallSide opposite(WallSide s) {
    return switch (s) {
      case WEST -> WallSide.EAST;
      case EAST -> WallSide.WEST;
      case NORTH -> WallSide.SOUTH;
      case SOUTH -> WallSide.NORTH;
    };
  }

  // выбираем уже поставленную дверь НА НУЖНОЙ СТЕНЕ, иначе вычисляем
  private Position pickDoorOnSideOrCompute(Room room, WallSide side) {
    Position best = null;
    int bestDist = Integer.MAX_VALUE;
    var center = room.getCenter();
    for (Position p : room.getDoorPositions()) {
      if (isOnWall(room, p, side)) {
        int d = Math.abs(center.getX() - p.getX()) + Math.abs(center.getY() - p.getY());
        if (d < bestDist) {
          bestDist = d;
          best = p;
        }
      }
    }
    if (best != null) return best;
    return computeDoorLocal(room, side);
  }

  private boolean isOnWall(Room room, Position p, WallSide side) {
    int left = room.getRelativeTopLeft().getX();
    int top = room.getRelativeTopLeft().getY();
    int right = left + room.getWidth() - 1;
    int bottom = top + room.getHeight() - 1;
    return switch (side) {
      case WEST -> p.getX() == left && p.getY() >= top && p.getY() <= bottom;
      case EAST -> p.getX() == right && p.getY() >= top && p.getY() <= bottom;
      case NORTH -> p.getY() == top && p.getX() >= left && p.getX() <= right;
      case SOUTH -> p.getY() == bottom && p.getX() >= left && p.getX() <= right;
    };
  }

  private Position computeDoorLocal(Room room, WallSide side) {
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

  private Position toAbsolute(List<Sector> sectors, Room room, Position local) {
    Sector s = findSectorForRoom(sectors, room);
    if (s == null) return local;
    return new Position(s.getStart().getX() + local.getX(), s.getStart().getY() + local.getY());
  }

  private Position roomCenterAbs(List<Sector> sectors, Room room) {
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
