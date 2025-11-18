package reneakar.presentation.screens;

import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.screen.Screen;
import java.io.IOException;
import java.util.List;
import reneakar.model.GameSession;
import reneakar.model.entities.Backpack;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Character;
import reneakar.model.entities.Player;
import reneakar.model.entities.enemies.*;
import reneakar.model.entities.items.Item;
import reneakar.model.entities.items.Treasure;
import reneakar.model.enums.*;
import reneakar.model.valueobjects.Position;

public class MainScreen extends GameScreen {
  // Размеры игрового поля (фиксированные)
  private static final int GAME_WIDTH = 80;
  private static final int GAME_HEIGHT = 24;

  // Вычисляем смещения для центрирования
  private static final int OFFSET_X = (WIDTH - GAME_WIDTH) / 2;
  private static final int OFFSET_Y = (HEIGHT - GAME_HEIGHT) / 2;

  private static final int STATUS_BAR_Y = OFFSET_Y + GAME_HEIGHT + 4;

  public MainScreen(Screen screen, TextGraphics tg) {
    super(screen, tg);
  }

  @Override
  public void render() {
    clearScreen();
    printText(0, STATUS_BAR_Y, COLOR_YELLOW, COLOR_BLACK, "Уровень:");
    printText(10, STATUS_BAR_Y, COLOR_YELLOW, COLOR_BLACK, "Здоровье:");
    printText(20, STATUS_BAR_Y, COLOR_YELLOW, COLOR_BLACK, "Золото:");
    printText(30, STATUS_BAR_Y, COLOR_YELLOW, COLOR_BLACK, "Броня:");
    printText(40, STATUS_BAR_Y, COLOR_YELLOW, COLOR_BLACK, "Опыт:");
    try {
      screen.refresh();
    } catch (IOException e) {
      System.out.println(e);
    }
  }

  public void printEvent(String event) {
    printText(0, 0, COLOR_GREY, COLOR_BLACK, event);
  }

  public void render(GameSession session) {
    Cell[][] grid = session.getCurrentLevel().getGrid();
    Player player = session.getPlayer();

    clearScreen();
    drawInstructions();
    drawGrid(grid, player);
    drawStatusBar(session);
    drawInventory(player.getBackpack());
    if (session.getGameState() == GameState.PAUSE) drawPause(grid);

    try {
      screen.refresh();
    } catch (IOException e) {
      System.out.println(e);
    }
  }

  private void drawInventory(Backpack backpack) {
    printText(WIDTH - OFFSET_X, OFFSET_Y, COLOR_WHITE, COLOR_BLACK, "Инвентарь:");

    List<Item> items = backpack.getItems();
    int step = 2;

    if (items.isEmpty()) {
      printText(WIDTH - OFFSET_X, HEIGHT / 3, COLOR_WHITE, COLOR_BLACK, "Тут пусто...");
      printText(WIDTH - OFFSET_X, HEIGHT / 3 * 2, COLOR_WHITE, COLOR_BLACK, "Как у меня в желудке");
    } else {
      for (int i = 0; i < items.size(); ++i) {
        printText(
            WIDTH - OFFSET_X,
            OFFSET_Y + step + i * step,
            COLOR_WHITE,
            COLOR_BLACK,
            String.valueOf(items.get(i)));
      }

      if (items.size() == backpack.getCapacity())
        printText(
            WIDTH - OFFSET_X,
            OFFSET_Y + step + backpack.getCapacity() * step,
            COLOR_RED,
            COLOR_BLACK,
            "ИНВЕНТАРЬ ПЕРЕПОЛНЕН!!");
    }
  }

  private void drawInstructions() {
    String instructions =
        "WASD - Движение. P - пауза. I - инвентарь. Q - выход. R - начать заново.";
    printText(OFFSET_X, 4, COLOR_WHITE, COLOR_BLACK, instructions);
  }

  private void drawPause(Cell[][] grid) {
    final int HEIGHT = grid.length;
    final int WIDTH = grid[0].length;

    final int PAUSE_LAYOUT = WIDTH / 5;
    final int PAUSE_GAP = 4;

    for (int y = PAUSE_GAP; y < HEIGHT - PAUSE_GAP; ++y) {
      for (int x = PAUSE_LAYOUT; x < PAUSE_LAYOUT * 2; ++x) {
        printText(x + OFFSET_X, y + OFFSET_Y, COLOR_WHITE, COLOR_WHITE, String.valueOf('#'));
      }
    }

    for (int y = PAUSE_GAP; y < HEIGHT - PAUSE_GAP; ++y) {
      for (int x = PAUSE_LAYOUT * 3; x < PAUSE_LAYOUT * 4; ++x) {
        printText(x + OFFSET_X, y + OFFSET_Y, COLOR_WHITE, COLOR_WHITE, String.valueOf('#'));
      }
    }
  }

  private void drawGrid(Cell[][] grid, Player player) {
    int height = Math.min(grid.length, GAME_HEIGHT);
    int width = Math.min(grid[0].length, GAME_WIDTH);

    for (int y = 0; y < height; y++) {
      for (int x = 0; x < width; x++) {
        Cell cell = grid[y][x];
        Position cellPos = cell.getPosition();

        // Проверяем, находится ли игрок на этой клетке
        if (player.getPosition().equals(cellPos)) {
          printText(x + OFFSET_X, y + OFFSET_Y, COLOR_YELLOW, COLOR_BLACK, "@");
          continue;
        }

        // Определяем что отрисовывать
        char symbol = ' ';
        TextColor color = COLOR_WHITE;

        // Приоритет: occupant (враги) > предметы > статичные объекты
        if (cell.hasOccupant()) {
          Character occupant = cell.getOccupant();
          if (occupant instanceof Enemy) {
            Enemy enemy = (Enemy) occupant;
            symbol = getEnemySymbol(enemy.getType());
            color = getEnemyColor(enemy.getType());
          }
        } else if (cell.hasItem()) {
          Item item = cell.getItem();
          symbol = getItemSymbol(item.getType());
          color = getItemColor(item.getType());
        } else {
          symbol = getCellTypeSymbol(cell.getType());
          color = getCellTypeColor(cell.getType());
        }

        printText(x + OFFSET_X, y + OFFSET_Y, color, COLOR_BLACK, String.valueOf(symbol));
      }
    }
  }

  private char getEnemySymbol(EnemyType type) {
    return switch (type) {
      case ZOMBIE -> 'Z';
      case VAMPIRE -> 'V';
      case GHOST -> 'G';
      case OGRE -> 'O';
      case SNAKEMAGE -> 'S';
    };
  }

  private TextColor getEnemyColor(EnemyType type) {
    return switch (type) {
      case ZOMBIE -> COLOR_GREEN;
      case VAMPIRE -> COLOR_RED;
      case GHOST -> COLOR_WHITE;
      case OGRE -> COLOR_YELLOW;
      case SNAKEMAGE -> COLOR_PURPLE;
    };
  }

  private char getItemSymbol(ItemType type) {
    return switch (type) {
      case TREASURE -> '$';
      case FOOD -> ':';
      case ELIXIR -> '!';
      case SCROLL -> '?';
      case WEAPON -> ')';
    };
  }

  private TextColor getItemColor(ItemType type) {
    return switch (type) {
      case TREASURE -> COLOR_YELLOW;
      case FOOD -> COLOR_GREEN;
      case ELIXIR -> COLOR_CYAN;
      case SCROLL -> COLOR_LIGHT_GRAY;
      case WEAPON -> COLOR_ORANGE;
    };
  }

  private char getCellTypeSymbol(CellType type) {
    return switch (type) {
      case WALL -> '#';
      case FLOOR, ROOMFLOOR -> '.';
      case DOOR -> '+';
      case CORRIDOR -> '*';
      case EXITLEVEL -> '>';
      default -> ' ';
    };
  }

  private TextColor getCellTypeColor(CellType type) {
    return switch (type) {
      case WALL -> COLOR_GREY;
      case FLOOR, ROOMFLOOR -> COLOR_WHITE;
      case DOOR -> new TextColor.RGB(139, 69, 19); // Коричневый
      case CORRIDOR -> COLOR_LIGHT_GRAY;
      case EXITLEVEL -> COLOR_GREEN;
      default -> COLOR_BLACK;
    };
  }

  private void drawStatusBar(GameSession session) {
    Player player = session.getPlayer();
    int levelNum = session.getCurrentLevelNumber();

    // Подсчитываем общее количество золота из сокровищ в рюкзаке
    int totalGold = 0;
    for (Item item : player.getBackpack().getItems()) {
      if (item instanceof Treasure) {
        totalGold += ((Treasure) item).getValue();
      }
    }

    // Формируем строку статуса
    String status =
        String.format(
            "Уровень: %d | HP: %d/%d | Золото: %d | Сила: %d | Ловкость: %d",
            levelNum,
            player.getCurrentHealth(),
            player.getMaxHealth(),
            totalGold,
            player.getStrength(),
            player.getAgility());

    // Отрисовываем статус-бар
    printText(OFFSET_X, STATUS_BAR_Y, COLOR_WHITE, COLOR_BLACK, status);

    // Отрисовываем HP с цветом в зависимости от процента здоровья
    double healthPercent = (double) player.getCurrentHealth() / player.getMaxHealth();
    TextColor hpColor;
    if (healthPercent < 0.3) {
      hpColor = COLOR_RED;
    } else if (healthPercent < 0.6) {
      hpColor = COLOR_YELLOW;
    } else {
      hpColor = COLOR_GREEN;
    }

    String hpText = String.format("HP: %d/%d", player.getCurrentHealth(), player.getMaxHealth());
    printText(OFFSET_X + 13, STATUS_BAR_Y, hpColor, COLOR_BLACK, hpText);
  }

  /**
   * Ожидает ввод с клавиатуры и возвращает нажатую клавишу
   *
   * @return KeyStroke или null при ошибке
   */
  public KeyStroke waitForInput() {
    try {
      return screen.readInput();
    } catch (IOException e) {
      System.out.println("Ошибка чтения ввода: " + e.getMessage());
      return null;
    }
  }
}
