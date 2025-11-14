package reneakar.controller;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;
import reneakar.datalayer.SaveManager;
import reneakar.model.GameSession;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.EquippableItem;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.entities.items.Item;
import reneakar.model.enums.CellType;
import reneakar.model.enums.Directions;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;
import reneakar.model.enums.GameState;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class GameController {
    private GameSession session;
    private final Scanner scanner = new Scanner(System.in);

    public GameController(GameSession session) {
        this.session = session;
    }

    public GameSession getSession() {
        return session;
    }

    public void startGame() {
        if (session != null) {
            session.setGameState(GameState.PLAYING);
            session.getCurrentLevel().printLevel();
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
        // ?? showPauseMenu();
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
        this.session = new GameSession(new Player(new Position(0, 0), 100, 100, 10, 15));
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
        Player player = session.getPlayer();
        Position newPosition = direction.move(player.getPosition());
        if (player.canMove(newPosition)) {
            player.move(newPosition);
//            Cell currentCell = session.getCurrentLevel().getGrid()[newPosition.getX()][newPosition.getY()];
//            if (currentCell.hasItem()) {
//                Item item = currentCell.getItem();
//                player.getBackpack().addItem(item);
//                currentCell.setItem(null);
//                System.out.println("Вы подобрали: " + item);
//            }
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

    private void showInventory() {
        System.out.println("=== ИНВЕНТАРЬ ===");
        session.getPlayer().getBackpack().getItems().forEach(item ->
                System.out.println("- " + item.getType())
        );
    }

    private void showCharacterStats() {
        Player player = session.getPlayer();
        System.out.println("=== ХАРАКТЕРИСТИКИ ===");
        System.out.println("Здоровье: " + player.getCurrentHealth() + "/" + player.getMaxHealth());
        System.out.println("Сила: " + player.getStrength());
        System.out.println("Ловкость: " + player.getAgility());
        System.out.println("Уровень: " + session.getCurrentLevelNumber());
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
            case 'r' -> restartGame();
            case 'i' -> showInventory();
            case 'c' -> showCharacterStats();
            case 'h' -> useItem(ItemType.WEAPON);
            case 'j' -> useItem(ItemType.FOOD);
            case 'k' -> useItem(ItemType.ELIXIR);
            case 'e' -> useItem(ItemType.SCROLL);
            default -> System.out.println("Неизвестная команда. Нажмите 'p' для помощи.");
        }
        checkLevelCompletion();

        if (session.getPlayer().getCurrentHealth() <= 0) {
            endGame(false);
        }

    }

    private void useItem(ItemType type) {
        List<Item> items = session.getPlayer().getBackpack().getItems().stream()
                .filter(item -> item.getType() == type)
                .toList();
        if (items.isEmpty()) {
            System.out.println("Нет предметов этого типа.");
            return;
        }
        System.out.println("Выберите предмет (" + (type == ItemType.WEAPON ? "0-" : "1-") + items.size() + "):");
        for (int i = 0; i < items.size(); i++) {
            System.out.println((i + 1) + ": " + items.get(i));
        }
        if (type == ItemType.WEAPON) {
            System.out.println("0: Убрать оружие из рук");
        }

        int choice;
        do {
            String playerInput = scanner.nextLine();
            if (playerInput.isBlank()) {
                System.out.println("Некорректный ввод. Попробуйте снова.");
                choice = -1;
                continue;
            }
            try {
                choice = Integer.parseInt(playerInput);
            } catch (NumberFormatException e) {
                System.out.println("Некорректный ввод. Попробуйте снова.");
                choice = -1;
            }
        } while (choice < 0 || choice > items.size());

        if (type == ItemType.WEAPON) {
            if (choice == 0) {
                if (session.getPlayer().getCurrentWeapon() != null) {
                    session.getPlayer().getCurrentWeapon().unequip(session.getPlayer());
                    System.out.println("Оружие снято.");
                } else {
                    System.out.println("Оружие не экипировано.");
                }
            } else {
                Item item = items.get(choice - 1);
                if (item instanceof EquippableItem) {
                    ((EquippableItem) item).equip(session.getPlayer());
                }
            }
        } else {
            if (choice >= 1) {
                Item item = items.get(choice - 1);
                if (item instanceof UsableItem) {
                    ((UsableItem) item).use(session.getPlayer());
                }
            }
        }
    }
    public void checkLevelCompletion() {
        Position playerPos = session.getPlayer().getPosition();
        Cell currentCell = session.getCurrentLevel().getGrid()[playerPos.getX()][playerPos.getY()];

        if(currentCell.getType() == CellType.EXITLEVEL) {
            System.out.println("Вы прошли уровень!");
            nextLevel();
        }
    }


}
