package reneakar.model.entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.items.Item;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.services.levelgenerator.generators.*;
import reneakar.model.services.levelgenerator.strategies.ConnectorFactory;
import reneakar.model.valueobjects.RoomConnection;

public class Level {

  private final int WIDTH;
  private final int HEIGHT;
  private final int level;

  // поля, отвечающие за генерацию подземелья
  private ArrayList<Sector> sectors = new ArrayList<>();
  private ArrayList<Corridor> corridors = new ArrayList<>();
  // поля, отвечающие за генерацию сущностей
  private ArrayList<Enemy> enemies = new ArrayList<>();
  private ArrayList<Item> items = new ArrayList<>();
  private Player player;
  private Room startRoom;

  private Cell[][] grid; // grid[y][x]

  public Level(int WIDTH, int HEIGHT, int level) {
    // конструктор делегирует другой конструктор передавая ему KRUSKAL
    this(WIDTH, HEIGHT, level, "KRUSKAL");
  }

  // позволяет выбрать стратегию связности ("PRIM" | "KRUSKAL" | "SIMPLE")
  public Level(int WIDTH, int HEIGHT, int level, String connectorName) {
    this.WIDTH = WIDTH;
    this.HEIGHT = HEIGHT;
    this.level = level;
    buildLevel(connectorName);
  }

  private void buildLevel(String connectorName) {
    // 1) Пустая сетка
    GridRasterizer rasterizer = new GridRasterizer();
    this.grid = rasterizer.initializeGrid(WIDTH, HEIGHT);

    // 2) Делим на секторы (каждый Sector генерирует Room локально)
    SectorPartitioner partitioner = new SectorPartitioner();
    this.sectors = new ArrayList<>(partitioner.partition(WIDTH, HEIGHT));

    // 3) Соединяем комнаты: считаем пары, ставим двери и строим коридоры
    RoomConnector connector = ConnectorFactory.createConnector(connectorName);
    DoorPositioner doorPositioner = new DoorPositioner();
    List<RoomConnection> connections = doorPositioner.placeDoors(this.sectors, connector);

    CorridorBuilder corridorBuilder = new CorridorBuilder();
    this.corridors = new ArrayList<>(corridorBuilder.buildCorridors(this.sectors, connections));

    // 4) Проецируем все в сетку
    assert this.grid != null;
    rasterizer.applyRoomsAndDoors(this.grid, this.sectors);
    rasterizer.applyCorridors(this.grid, this.corridors);

    // 5) генерируем юнитов
    List<Room> rooms = sectors.stream().map(Sector::getRoom).toList();
    this.startRoom = getStartRoom(rooms);

    // 5.1 Размещаем игрока (определяет стартовую комнату)
    PlayerSpawner playerSpawner = new PlayerSpawner();
    this.player = playerSpawner.spawnPlayer(sectors, startRoom);

    // 5.2 Генерируем предметы (во всех комнатах)
    ItemGenerator itemGenerator = new ItemGenerator();
    this.items = new ArrayList<>(itemGenerator.generateItems(sectors));

    // 5.3 Генерируем врагов (во всех комнатах кроме стартовой)
    //    EnemyGenerator enemyGenerator = new EnemyGenerator();
    //    this.enemies = new ArrayList<>(enemyGenerator.generateEnemies(sectors, startRoom, level));
  }

  private Room getStartRoom(List<Room> rooms) {
    Random rd = new Random();
    return rooms.get(rd.nextInt(rooms.size() - 1));
  }

  // debug
  public void printLevel() {
    if (grid == null || HEIGHT <= 0 || WIDTH <= 0) return;

    for (int y = 1; y < HEIGHT - 1; y++) {
      for (int x = 1; x < WIDTH - 1; x++) {
        Cell currentCell = grid[y][x];

        // Проверяем, есть ли на клетке игрок
        if (player != null && player.getPosition().equals(currentCell.getPosition())) {
          System.out.print('@');
          continue;
        }

        // Проверяем обычные типы клеток
        switch (currentCell.getType()) {
          case NULL -> System.out.print(' ');
          case FLOOR, ROOMFLOOR -> {
            // Проверяем, есть ли occupant на клетке
            if (currentCell.hasOccupant()) {
              Character occupant = currentCell.getOccupant();
              if (occupant instanceof Enemy) {
                System.out.print('E'); // Враг
              } else {
                System.out.print('.'); // Пустой пол
              }
            } else {
              // Проверяем предметы (они могут быть на полу без occupant)
              boolean hasItem = false;
              if (items != null) {
                for (Item item : items) {
                  if (item.getPosition().equals(currentCell.getPosition())) {
                    System.out.print('i'); // Предмет
                    hasItem = true;
                    break;
                  }
                }
              }
              if (!hasItem) {
                System.out.print('.'); // Пустой пол
              }
            }
          }
          case WALL -> System.out.print('#');
          case DOOR -> System.out.print('+');
          case CORRIDOR -> System.out.print('*');
          default -> System.out.print('?');
        }
      }
      System.out.println();
    }
  }

  public void printSectorsInfo() {
    System.out.println("=== Секторы уровня " + level + " ===");
    for (int i = 0; i < sectors.size(); i++) {
      Sector sector = sectors.get(i);
      System.out.printf(
          "Сектор %d: Sector[%d,%d -> %d,%d] (размер: %dx%d)%n",
          i,
          sector.getStart().getX(),
          sector.getStart().getY(),
          sector.getEnd().getX(),
          sector.getEnd().getY(),
          sector.getWidth(),
          sector.getHeight());
    }
    System.out.println("=============================");
  }

  public void printConnections(List<RoomConnection> connections) {
    for (RoomConnection connection : connections) {
      System.out.println(connection);
    }
  }
}
