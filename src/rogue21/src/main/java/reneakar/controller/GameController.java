package reneakar.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import reneakar.datalayer.SaveManager;
import reneakar.datalayer.Statistics;
import reneakar.model.GameSession;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Level;
import reneakar.model.entities.Player;
import reneakar.model.entities.enemies.*;
import reneakar.model.entities.enemies.algorithms.Graph;
import reneakar.model.entities.items.*;
import reneakar.model.enums.CellType;
import reneakar.model.enums.Directions;
import reneakar.model.enums.EnemyType;
import reneakar.model.enums.GameState;
import reneakar.model.valueobjects.Position;

import java.util.Set;

import reneakar.model.utils.VisibilityCalculator;

public class GameController {
  private GameSession session;

  public GameController(GameSession session) {
    this.session = session;
  }

  public GameSession getSession() {
    return session;
  }

  public void startGame() {
    if (session != null) {
      session.setGameState(GameState.PLAYING);
      updateVisibility(session.getCurrentLevel().getGrid(), session.getPlayer().getPosition());
    }
  }

  public void nextLevel() {
    final int MAX_LEVEL = 10;

    if (session.getCurrentLevelNumber() >= MAX_LEVEL) {
      endGame(true);
      return;
    }

    session.nextLevel();
    updateVisibility(session.getCurrentLevel().getGrid(), session.getPlayer().getPosition());
    saveProgress();
  }

  public void pauseGame() {
    session.setGameState(GameState.PAUSE);
  }

  public void resumeGame() {
    session.setGameState(GameState.PLAYING);
  }

  public void finishGame() {
    try {
      // Сохраняем финальные характеристики игрока в статистику
      Statistics stats = session.getStatistics();
      Player player = session.getPlayer();
      stats.setFinalStrength(player.getStrength());
      stats.setFinalAgility(player.getAgility());
      stats.setFinalMaxHealth(player.getMaxHealth());

      SaveManager.saveStatistics(stats);
      SaveManager.deleteCurrentSession();
    } catch (IOException e) {
      System.out.println("Ошибка сохранения статистики: " + e.getMessage());
    }
  }

  public void endGame(boolean won) {
    session.setGameState(won ? GameState.GAMEWON : GameState.GAMEOVER);
    finishGame();
  }

  private void restartGame() {
    this.session = new GameSession();
    startGame();
  }

  public void saveProgress() {
    try {
      SaveManager.saveCurrentSession(session);
      session.addLog("Прогресс сохранен!");
    } catch (IOException e) {
      session.addLog("Ошибка сохранения: " + e.getMessage());
    }
  }

  private void exitToMainMenu() {
    session.addLog("Выход в главное меню...");
    session.setGameState(GameState.MENU);
    saveProgress();
  }

  private void movePlayer(Directions direction) {
    List<Cell> cells = new ArrayList<>();
    Cell[][] grid = session.getCurrentLevel().getGrid();
    for (Cell[] row : grid) {
      cells.addAll(Arrays.asList(row));
    }

    Player player = session.getPlayer();
    Position newPosition = direction.move(player.getPosition());
    if (player.canMove(cells, newPosition)) {
      Cell newCell = grid[newPosition.y()][newPosition.x()];
      if (newCell.hasItem() && player.canTakeItem()) {
        Item item = newCell.getItem();
        player.getBackpack().addItem(item);
        String itemName = getItemDisplayName(item);
        session.addLog("Вы подобрали: " + itemName);

        newCell.setItem(null);
      }
      player.move(newPosition);
    }
  }

  private void moveEnemies() {
    Player player = session.getPlayer();
    ArrayList<Enemy> enemies = session.getEnemies();

    List<Cell> cells = new ArrayList<>();
    Cell[][] grid = session.getCurrentLevel().getGrid();
    for (Cell[] row : grid) {
      cells.addAll(Arrays.asList(row));
    }

    for (Enemy enemy : enemies) {
      Position enemyPos = enemy.getPosition();
      Position enemyOldPos = enemyPos;

      enemyPos = enemy.followPattern(cells);

      Cell playerCell = null, thisCell = null;

      for (Cell cell : cells) {
        if (cell.getPosition().equals(player.getPosition())) {
          playerCell = cell;
        }
        if (cell.getPosition().equals(enemy.getPosition())) {
          thisCell = cell;
        }
      }
      Graph graph = new Graph(cells, thisCell, playerCell);

      List<Cell> path = graph.getPath(thisCell, playerCell);
      if (!path.isEmpty() && path.size() <= enemy.getAgility() / 10) {
        if (enemy.getType() == EnemyType.OGRE) {
          enemyPos = new Position(path.get(2).getPosition().y(), path.get(2).getPosition().x());
        } else {
          enemyPos = new Position(path.get(1).getPosition().y(), path.get(1).getPosition().x());
        }
      }

      switch (enemy.getType()) {
        case EnemyType.GHOST:
          assert enemy instanceof Ghost;
          if (((Ghost) enemy).canMove(cells, enemyPos)) {
            ((Ghost) enemy).move(enemyPos);
          }
          break;
        case EnemyType.ZOMBIE:
          assert enemy instanceof Zombie;
          if (((Zombie) enemy).canMove(cells, enemyPos)) {
            ((Zombie) enemy).move(enemyPos);
          }
          break;
        case EnemyType.VAMPIRE:
          assert enemy instanceof Vampire;
          if (((Vampire) enemy).canMove(cells, enemyPos)) {
            ((Vampire) enemy).move(enemyPos);
          }
          break;
        case EnemyType.OGRE:
          assert enemy instanceof Ogre;
          if (((Ogre) enemy).canMove(cells, enemyPos)) {
            ((Ogre) enemy).move(enemyPos);
          }
          break;
        case EnemyType.SNAKEMAGE:
          assert enemy instanceof SnakeMage;
          if (((SnakeMage) enemy).canMove(cells, enemyPos)) {
            ((SnakeMage) enemy).move(enemyPos);
          }
          break;
        default: {
        }
      }

      grid[enemyOldPos.y()][enemyOldPos.x()].setOccupant(null);
      grid[enemyOldPos.y()][enemyOldPos.x()].setType(CellType.FLOOR);

      grid[enemyPos.y()][enemyPos.x()].setOccupant(enemy);
    }
  }

  private void attackFromEnemies() {
    Player player = session.getPlayer();
    ArrayList<Enemy> enemies = session.getEnemies();

    for (Enemy enemy : enemies) {
      switch (enemy.getType()) {
        case EnemyType.GHOST:
          assert enemy instanceof Ghost;
          if (((Ghost) enemy).canAttack(player)) {
            ((Ghost) enemy).attack(player);
          }
          break;
        case EnemyType.ZOMBIE:
          assert enemy instanceof Zombie;
          if (((Zombie) enemy).canAttack(player)) {
            ((Zombie) enemy).attack(player);
          }
          break;
        case EnemyType.VAMPIRE:
          assert enemy instanceof Vampire;
          if (((Vampire) enemy).canAttack(player)) {
            ((Vampire) enemy).attack(player);
          }
          break;
        case EnemyType.OGRE:
          assert enemy instanceof Ogre;
          if (((Ogre) enemy).canAttack(player)) {
            ((Ogre) enemy).attack(player);
          }
          break;
        case EnemyType.SNAKEMAGE:
          assert enemy instanceof SnakeMage;
          if (((SnakeMage) enemy).canAttack(player)) {
            ((SnakeMage) enemy).attack(player);
          }
          break;
        default: {
        }
      }
    }
  }

  private void showGameOverScreen() {
    boolean won = session.getGameState() == GameState.GAMEWON;
  }

  private void handlePauseMenuInput(char input) {
    switch (input) {
      case 'p' -> resumeGame();
      case 'r' -> restartGame();
      default -> {
      }
    }
  }

  private void handleGameOverInput(char input) {
    switch (input) {
      case 'r' -> restartGame();
      case 'q', 'm' -> exitToMainMenu();
      default -> showGameOverScreen();
    }
  }

  public void handleInput(char input) {
    if (session.getGameState() == GameState.PAUSE) {
      handlePauseMenuInput(input);
      return;
    }

    if (session.getGameState() == GameState.GAMEOVER
            || session.getGameState() == GameState.GAMEWON) {
      handleGameOverInput(input);
      return;
    }

    switch (input) {
      case 'w' -> movePlayer(Directions.UP);
      case 'a' -> movePlayer(Directions.LEFT);
      case 's' -> movePlayer(Directions.DOWN);
      case 'd' -> movePlayer(Directions.RIGHT);
      case 'p' -> pauseGame();
      case '^' -> session.getPlayer().selectPreviousItem();
      case 'v' -> session.getPlayer().selectNextItem();
      case 'e' -> useSelectedItem();
      case 'x' -> dropSelectedItem();
      case 'q' -> exitToMainMenu();

      default -> {
      }
    }


    // TODO: посчитать расстояние между игрооком и монстром
    //      и поставить флаг преследования
    // TODO: оживить атаку монстров

    Player player = session.getPlayer();
    ArrayList<Enemy> enemies = session.getEnemies();

    moveEnemies();
    attackFromEnemies();

    updateVisibility(session.getCurrentLevel().getGrid(), session.getPlayer().getPosition());
    checkLevelCompletion();

    if (session.getPlayer().getCurrentHealth() <= 0) {
      endGame(false);
    }
  }

  private void useSelectedItem() {
    Item item = session.getPlayer().getSelectedItem();

    if (item == null) {
      session.addLog("Инвентарь пуст!");
      return;
    }

    // Используем предмет в зависимости от типа
    switch (item.getType()) {
      case WEAPON -> {
        Weapon weapon = (Weapon) item;

        if (weapon.isEquipped()) {
          // Если оружие уже экипировано - снимаем его
          weapon.unequip(
                  Arrays.stream(session.getCurrentLevel().getGrid()).flatMap(Arrays::stream).toList(),
                  session.getPlayer());
          session.addLog("Снято: " + getItemDisplayName(weapon));
        } else {
          // Иначе экипируем
          session.getPlayer().equip(weapon, session.getCurrentLevel().getGrid());
          session.addLog("Экипировано: " + getItemDisplayName(weapon));
        }
      }
      case FOOD -> {
        Food food = (Food) item;
        int oldHealth = session.getPlayer().getCurrentHealth();
        food.use(session.getPlayer());
        int healthGain = session.getPlayer().getCurrentHealth() - oldHealth;
        session.addLog("Использовано: " + getItemDisplayName(food));
        if (healthGain > 0) {
          session.addLog("Здоровье восстановлено: +" + healthGain);
        }
        session.getPlayer().getBackpack().removeItem(item);
      }
      case ELIXIR -> {
        Elixir elixir = (Elixir) item;
        int oldHealth = session.getPlayer().getCurrentHealth();
        int oldMaxHealth = session.getPlayer().getMaxHealth();
        int oldStrength = session.getPlayer().getStrength();
        int oldAgility = session.getPlayer().getAgility();

        elixir.use(session.getPlayer());

        session.addLog("Использовано: " + getItemDisplayName(elixir));

        // Логируем изменения
        int healthDiff = session.getPlayer().getCurrentHealth() - oldHealth;
        int maxHealthDiff = session.getPlayer().getMaxHealth() - oldMaxHealth;
        int strengthDiff = session.getPlayer().getStrength() - oldStrength;
        int agilityDiff = session.getPlayer().getAgility() - oldAgility;

        if (healthDiff > 0) session.addLog("Здоровье: +" + healthDiff);
        if (maxHealthDiff > 0) session.addLog("Макс. HP: +" + maxHealthDiff);
        if (strengthDiff > 0) session.addLog("Сила: +" + strengthDiff);
        if (agilityDiff > 0) session.addLog("Ловкость: +" + agilityDiff);

        session.getPlayer().getBackpack().removeItem(item);
      }
      case SCROLL -> {
        Scroll scroll = (Scroll) item;
        int oldMaxHealth = session.getPlayer().getMaxHealth();
        int oldStrength = session.getPlayer().getStrength();
        int oldAgility = session.getPlayer().getAgility();

        scroll.use(session.getPlayer());

        session.addLog("Использовано: " + getItemDisplayName(scroll));

        // Логируем изменения
        int maxHealthDiff = session.getPlayer().getMaxHealth() - oldMaxHealth;
        int strengthDiff = session.getPlayer().getStrength() - oldStrength;
        int agilityDiff = session.getPlayer().getAgility() - oldAgility;

        if (maxHealthDiff > 0) session.addLog("Макс. HP: +" + maxHealthDiff);
        if (strengthDiff > 0) session.addLog("Сила: +" + strengthDiff);
        if (agilityDiff > 0) session.addLog("Ловкость: +" + agilityDiff);

        session.getPlayer().getBackpack().removeItem(item);
      }
      case TREASURE -> session.addLog("Сокровище нельзя использовать");
    }
  }

  public void checkLevelCompletion() {
    Position playerPos = session.getPlayer().getPosition();
    Cell currentCell = session.getCurrentLevel().getGrid()[playerPos.y()][playerPos.x()];

    if (currentCell.getType() == CellType.EXITLEVEL) {
      session.addLog("Вы прошли уровень!");
      nextLevel();
    }
  }

  private String getItemDisplayName(Item item) {
    return switch (item.getSubType()) {
      case GOLD_COINS -> "Золотые монеты";
      case SILVER_BARS -> "Серебряные слитки";
      case DIAMOND -> "Алмаз";
      case BREAD -> "Хлеб";
      case APPLE -> "Яблоко";
      case MEAT -> "Мясо";
      case HEALTH_ELIXIR -> "Эликсир здоровья";
      case STRENGTH_ELIXIR -> "Эликсир силы";
      case AGILITY_ELIXIR -> "Эликсир ловкости";
      case HEALTH_SCROLL -> "Свиток здоровья";
      case STRENGTH_SCROLL -> "Свиток силы";
      case AGILITY_SCROLL -> "Свиток ловкости";
      case SWORD -> "Меч";
      case DAGGER -> "Кинжал";
      case STAFF -> "Посох";
    };
  }

  private void dropSelectedItem() {
    Item item = session.getPlayer().getSelectedItem();

    if (item == null) {
      session.addLog("Нечего выбрасывать!");
      return;
    }

    Position dropPos;
    Cell[][] grid = session.getCurrentLevel().getGrid();

    if (item instanceof Weapon weapon) {
      // Для оружия используем специальный метод
      dropPos =
              weapon.dropToGround(
                      Arrays.stream(grid).flatMap(Arrays::stream).toList(), session.getPlayer());

      // Оружие уже удалено из рюкзака в dropToGround()
    } else {
      // Для остальных предметов - просто ищем свободную клетку
      dropPos = findNearestFreeCell();

      if (dropPos != null) {
        // Удаляем из рюкзака
        session.getPlayer().getBackpack().removeItem(item);
      }
    }

    if (dropPos != null) {
      // Размещаем на карте
      grid[dropPos.y()][dropPos.x()].setItem(item);
      session.addLog("Выброшено: " + getItemDisplayName(item));
    } else {
      session.addLog("Нет места для выбрасывания!");
    }
  }

  private Position findNearestFreeCell() {
    Player player = session.getPlayer();
    Cell[][] grid = session.getCurrentLevel().getGrid();

    // Проверяем соседние клетки
    int[][] directions = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    for (int[] dir : directions) {
      int newX = player.getPosition().x() + dir[0];
      int newY = player.getPosition().y() + dir[1];

      if (newX >= 0 && newX < grid[0].length && newY >= 0 && newY < grid.length) {
        Cell cell = grid[newY][newX];
        if (!cell.hasItem() && cell.isPassable()) {
          return new Position(newX, newY);
        }
      }
    }

    // Если нет свободной - под игроком
    Cell playerCell = grid[player.getPosition().y()][player.getPosition().x()];
    if (!playerCell.hasItem()) {
      return player.getPosition();
    }

    return null;
  }


  private void updateVisibility(Cell[][] grid, Position playerPos) {
    for (Cell[] row : grid) {
      for (Cell cell : row) {
        cell.setVisible(false); // Сбрасываем видимость
      }
    }

    Set<Position> visiblePositions;

    if (VisibilityCalculator.isInRoom(grid, playerPos)) {
      visiblePositions = VisibilityCalculator.getRoomCells(grid, playerPos);
    } else {
      visiblePositions = VisibilityCalculator.calculateVisibleCells(grid, playerPos);
    }

    for (Position pos : visiblePositions) {
      Cell cell = grid[pos.y()][pos.x()];
      cell.setVisible(true);
      cell.setExplored(true); // Помечаем как исследованную
    }
  }
}
