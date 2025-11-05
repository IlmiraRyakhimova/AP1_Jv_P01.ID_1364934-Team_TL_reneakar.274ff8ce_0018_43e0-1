package reneakar.model.entities;

import static reneakar.model.enums.CellType.NULL;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.items.Item;
import reneakar.model.valueobjects.Position;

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

    // 1) Создать пустую сетку клеток уровня
    initializeGrid();
    // 2) создать комнаты и добавить их в grid, при этом поменять тип клеток
    // у стен и дверей
    splitGridOnSectors();
    updateGrid();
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
