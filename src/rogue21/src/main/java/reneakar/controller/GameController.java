package reneakar.controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import reneakar.datalayer.SaveManager;
import reneakar.model.GameSession;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.EquippableItem;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.entities.items.*;
import reneakar.model.enums.CellType;
import reneakar.model.enums.Directions;
import reneakar.model.enums.GameState;
import reneakar.model.enums.ItemType;
import reneakar.model.enums.ItemSubType;
import reneakar.model.valueobjects.Position;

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
        }
    }


    public void nextLevel() {
        final int MAX_LEVEL = 10;

        if (session.getCurrentLevelNumber() >= MAX_LEVEL) {
            endGame(true);
            return;
        }

        session.nextLevel();
        saveProgress();
        session.getCurrentLevel().printLevel();
    }

    public void pauseGame() {
        session.setGameState(GameState.PAUSE);
    }

    public void resumeGame() {
        session.setGameState(GameState.PLAYING);
    }


    public void finishGame() {
        try {
            SaveManager.saveStatistics(session.getStatistics());
            SaveManager.deleteCurrentSession();
            System.out.println("Статистика сохранена!");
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
            System.out.println("Прогресс сохранен!");
        } catch (IOException e) {
            System.out.println("Ошибка сохранения: " + e.getMessage());
        }
    }


    private void exitToMainMenu() {
        System.out.println("Выход в главное меню...");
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

    private void showPauseMenu() {
        System.out.println("=== ПАУЗА ===");
        System.out.println("p - Продолжить");
        System.out.println("r - Начать заново");
        System.out.println("s - Сохранить игру");
        System.out.println("q - Выйти в меню");
    }

    private void showGameOverScreen() {
        boolean won = session.getGameState() == GameState.GAMEWON;
        System.out.println(won ? "=== ПОБЕДА! ===" : "=== ИГРА ОКОНЧЕНА ===");
        System.out.println("r - Начать заново");
        System.out.println("m - Главное меню");
        System.out.println("q - Выйти из игры");
    }

    private void handlePauseMenuInput(char input) {
        switch (input) {
            case 'p' -> resumeGame();
            case 'r' -> restartGame();
            case 'q' -> exitToMainMenu();
            case 's' -> saveProgress();
            default -> showPauseMenu();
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
        input = Character.toLowerCase(input);
        if (session.getGameState() == GameState.PAUSE) {
            handlePauseMenuInput(input);
            return;
        }

        if (session.getGameState() == GameState.GAMEOVER ||
                session.getGameState() == GameState.GAMEWON) {
            handleGameOverInput(input);
            return;
        }

        switch (input) {
            case 'w' -> movePlayer(Directions.UP);
            case 'a' -> movePlayer(Directions.LEFT);
            case 's' -> movePlayer(Directions.DOWN);
            case 'd' -> movePlayer(Directions.RIGHT);
            case 'p' -> pauseGame();
//            case 'p', 'q' -> pauseGame();
            case '^' -> session.getPlayer().selectPreviousItem();
            case 'v' -> session.getPlayer().selectNextItem();
            case 'e' -> useSelectedItem();
            default -> {}
        }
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
            case WEAPON -> session.getPlayer().equip((Weapon) item, session.getCurrentLevel().getGrid());
            case FOOD ->session.getPlayer().use((Food) item);
            case ELIXIR -> session.getPlayer().use((Elixir) item);
            case SCROLL -> session.getPlayer().use((Scroll) item);
            case TREASURE -> session.addLog("Сокровище нельзя использовать");
        }
        session.getPlayer().getBackpack().removeItem(item);
    }
    public void checkLevelCompletion() {
        Position playerPos = session.getPlayer().getPosition();
        Cell currentCell = session.getCurrentLevel().getGrid()[playerPos.y()][playerPos.x()];

        if(currentCell.getType() == CellType.EXITLEVEL) {
            System.out.println("Вы прошли уровень!");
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


}
