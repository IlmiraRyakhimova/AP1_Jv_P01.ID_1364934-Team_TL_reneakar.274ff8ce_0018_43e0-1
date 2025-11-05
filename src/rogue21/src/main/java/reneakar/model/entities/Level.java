package reneakar.model.entities;

import static reneakar.model.enums.CellType.NULL;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.items.Item;
import reneakar.model.enums.WallSide;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.services.levelgenerator.strategies.ConnectorFactory;
import reneakar.model.valueobjects.Position;
import reneakar.model.valueobjects.RoomConnection;

public class Level {

  //    Размеры уровня (окна). Дима говорит 80 на 22, спроси у него поподробнее
  private final int WIDTH;
  private final int HEIGHT;
  //    номер уровня
  private int level;
  //    список комнат
  private ArrayList<Sector> sectors;
  //    список коридоров
  private ArrayList<Corridor> corridors;
  //    список врагов
  private ArrayList<Enemy> enemies;
  //    список предметов
  private ArrayList<Item> items;
  //    матрица клеток
  private Cell[][] grid; // grid[y][x] где y=0..21, x=0..79

  public Level(int WIDTH, int HEIGHT, int level) {
    this.WIDTH = WIDTH;
    this.HEIGHT = HEIGHT;
    this.level = level;

    initializeGrid(); // 1. Пустая сетка
    splitGridOnSectors(); // 2. Делим на секторы + 3. Комнаты в секторах
    connectRoomsWithDoors(); // 4. Соединяем комнаты + двери
    updateGrid(); // 5. Обновляем сетку уровня
  }

  //    Инициализация уровня:
  //        1) Создать пустую сетку клеток уровня
  //        2) создать комнаты и добавить их в grid, при этом поменять тип клеток
  //           у стен и дверей
  //        3) соединить двери комнат и коридоры
  //        4) разместить игрока
  //        5) добавить врагов и предметы
  //
  //
  //        ну и методы генерации рандомных комнат, предметов, врагов и вспомогательные методы.
  private void initializeGrid() {
    grid = new Cell[HEIGHT][WIDTH];

    for (int y = 0; y < HEIGHT; ++y) {
      for (int x = 0; x < WIDTH; ++x) {
        grid[y][x] = new Cell(NULL, new Position(x, y));
      }
    }
  }

  private void splitGridOnSectors() {
    sectors = new ArrayList<>();

    int sectorWidth = WIDTH / 3;
    int sectorHeight = HEIGHT / 3;
    int remainderX = WIDTH % 3;
    int remainderY = HEIGHT % 3;

    for (int row = 0; row < 3; row++) {
      for (int col = 0; col < 3; col++) {
        // Вычисляем начальные координаты
        int startX = col * sectorWidth;
        int startY = row * sectorHeight;

        // Вычисляем конечные координаты с учетом остатков
        int endX = startX + sectorWidth - 1;
        int endY = startY + sectorHeight - 1;

        // Распределяем остатки по последним секторам
        if (col == 2) endX += remainderX;
        if (row == 2) endY += remainderY;

        Sector sector = new Sector(new Position(startX, startY), new Position(endX, endY));
        sectors.add(sector);
      }
    }

    printSectorsInfo();
  }

  private void connectRoomsWithDoors() {
    // 1. Получить комнаты в абсолютных координатах
    List<Room> rooms = getRooms();

    // 2. Сгенерировать соединения
    RoomConnector connector = ConnectorFactory.createConnector("SIMPLE");
    List<RoomConnection> connections = connector.generateConnections(rooms);

    // 3. Для каждого соединения найти позиции дверей
    for (RoomConnection connection : connections) {
      // Найти, где ставить двери между комнатами
      Position doorPos1 = findDoorPosition(connection.roomA(), connection.roomB());
      Position doorPos2 = findDoorPosition(connection.roomB(), connection.roomA());

      // Добавить двери в комнаты
      connection.roomA().addDoor(doorPos1);
      connection.roomB().addDoor(doorPos2);
    }
  }

  private Position findDoorPosition(Room roomA, Room roomB) {
    WallSide roomADoorWallSide = getDoorWallSide(roomA, roomB);
    return getDoorPosition(roomA, roomADoorWallSide);
  }

  private WallSide getDoorWallSide(Room roomA, Room roomB) {
    Position ca = getRoomAbsoluteCenter(roomA);
    Position cb = getRoomAbsoluteCenter(roomB);
    int dx = cb.getX() - ca.getX();
    int dy = cb.getY() - ca.getY();

    if (Math.abs(dx) >= Math.abs(dy)) {
      return dx < 0 ? WallSide.WEST : WallSide.EAST;
    } else {
      return dy < 0 ? WallSide.SOUTH : WallSide.NORTH;
    }
  }

  private Sector findSectorForRoom(Room room) {
    for (Sector s : sectors) {
      if (s.getRoom() == room) return s;
    }
    return null;
  }

  // Абсолютный центр комнаты: сектор.start + локальный центр
  private Position getRoomAbsoluteCenter(Room room) {
    Sector sector = findSectorForRoom(room);
    Position cLocal = room.getCenter();
    if (sector != null) {
      return new Position(
          sector.getStart().getX() + cLocal.getX(), sector.getStart().getY() + cLocal.getY());
    }
    // fallback: если передан абсолютный topLeft
    if (room.getAbsoluteTopLeft() != null) {
      int dx = room.getCenter().getX() - room.getRelativeTopLeft().getX();
      int dy = room.getCenter().getY() - room.getRelativeTopLeft().getY();
      return new Position(
          room.getAbsoluteTopLeft().getX() + dx, room.getAbsoluteTopLeft().getY() + dy);
    }
    return cLocal;
  }

  private List<Room> getRooms() {
    List<Room> rooms = new ArrayList<>();
    for (Sector sector : sectors) {
      rooms.add(sector.getRoom());
    }

    return rooms;
  }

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

        switch (side) {
            case WEST:
                return new Position(left, clamp(midY, safeTop, safeBottom));
            case EAST:
                return new Position(right, clamp(midY, safeTop, safeBottom));
            case NORTH:
                return new Position(clamp(midX, safeLeft, safeRight), top);
            case SOUTH:
                return new Position(clamp(midX, safeLeft, safeRight), bottom);
            default:
                return new Position(midX, top);
        }
    }

    private int clamp(int v, int a, int b) {
        if (a > b) return v; // узкая стена — оставляем как есть
        return Math.max(a, Math.min(v, b));
    }

  private void updateGrid() {
    for (Sector sec : sectors) {
      int startX = sec.getStart().getX();
      int startY = sec.getStart().getY();

      Room currentRoom = sec.getRoom();
      List<Cell> cells = currentRoom.getCells();

      for (Cell cell : cells) {
        if (cell.getType() != NULL) {
          int x = startX + cell.getPosition().getX();
          int y = startY + cell.getPosition().getY();
          grid[y][x].setType(cell.getType());
        }
      }
    }
  }

  // debug
  public void printLevel() {
    for (int y = 1; y < HEIGHT - 1; y++) {
      for (int x = 1; x < WIDTH - 1; x++) {
        switch (grid[y][x].getType()) {
          case NULL:
          case FLOOR:
            System.out.print(' ');
            break;
          case WALL:
            System.out.print('#');
            break;
          case DOOR:
            System.out.print('+');
            break;
          case CORRIDOR:
            System.out.print('*');
            break;
        }
      }
      System.out.println();
    }
  }

  private void printSectorsInfo() {
    System.out.println("=== Секторы уровня " + level + " ===");
    for (int i = 0; i < sectors.size(); i++) {
      Sector sector = sectors.get(i);
      System.out.printf(
          "Сектор %d: %s (размер: %dx%d)%n", i, sector, sector.getWidth(), sector.getHeight());
    }
    System.out.println("=============================");
  }
}
