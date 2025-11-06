package reneakar.model.entities;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.items.Item;
import reneakar.model.services.levelgenerator.algorithms.connectors.RoomConnector;
import reneakar.model.services.levelgenerator.generators.DoorAndCorridorPositioner;
import reneakar.model.services.levelgenerator.generators.GridRasterizer;
import reneakar.model.services.levelgenerator.generators.SectorPartitioner;
import reneakar.model.services.levelgenerator.strategies.ConnectorFactory;
import reneakar.model.valueobjects.RoomConnection;

public class Level {

  private final int WIDTH;
  private final int HEIGHT;
  private int level;

  private ArrayList<Sector> sectors;
  private ArrayList<Corridor> corridors = new ArrayList<>();
  private ArrayList<Enemy> enemies;
  private ArrayList<Item> items;
  private Cell[][] grid; // grid[y][x]

  public Level(int WIDTH, int HEIGHT, int level) {
    this.WIDTH = WIDTH;
    this.HEIGHT = HEIGHT;
    this.level = level;

    // 1) Пустая сетка
    GridRasterizer rasterizer = new GridRasterizer();
    this.grid = rasterizer.initializeGrid(WIDTH, HEIGHT);

    // 2) Делим на секторы (каждый Sector генерирует Room локально)
    SectorPartitioner partitioner = new SectorPartitioner();
    this.sectors = new ArrayList<>(partitioner.partition(WIDTH, HEIGHT));

    // 3) Соединяем комнаты: считаем пары и ставим двери
    // PRIM/KRUSKAL/SIMPLE
    RoomConnector connector = ConnectorFactory.createConnector("KRUSKAL");
    DoorAndCorridorPositioner doorPositioner = new DoorAndCorridorPositioner();
    doorPositioner.placeDoorsAndCorridors(this.sectors, this.corridors, connector);

    // 4) Проецируем комнаты и двери в сетку
    rasterizer.applyRoomsAndDoors(this.grid, this.sectors);
    rasterizer.applyCorridors(this.grid, this.corridors);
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
