package reneakar.controller;

import reneakar.datalayer.SaveManager;
import reneakar.datalayer.Statistics;
import reneakar.model.GameSession;
import reneakar.model.entities.Player;
import reneakar.model.valueobjects.Position;
import reneakar.model.enums.GameState;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class MenuController {
    private GameSession session;
    private final Scanner scanner = new Scanner(System.in);
    private boolean running = true;

    public MenuController() {
        this.session = null;
    }

    public void showMainMenu() {
        while (running) {
            System.out.println("=== ROGUE - ГЛАВНОЕ МЕНЮ ===");
            System.out.println("1 - Новая игра");
            System.out.println("2 - Загрузить игру");
            System.out.println("3 - Таблица лидеров");
            System.out.println("4 - Выйти из игры");
            System.out.print("Выберите опцию: ");

            String input = scanner.nextLine();
            handleMainMenuInput(input);
        }
    }

    private void handleMainMenuInput(String input) {
        switch (input.trim()) {
            case "1" -> startNewGame();
            case "2" -> loadGame();
            case "3" -> showLeaderboard();
            case "4" -> exitGame();
            default -> {
                System.out.println("Неверный ввод. Попробуйте снова.");
                System.out.println();
            }
        }
    }

    private void startNewGame() {
        System.out.println("Запуск новой игры...");

        Player player = new Player(new Position(0, 0), 100, 100, 10, 15);
        this.session = new GameSession(player);


        GameController gameController = new GameController(session);

        System.out.println("Игра началась! Управление:");
        System.out.println("WASD - движение");
        System.out.println("P - пауза");
        System.out.println("I - инвентарь");
        System.out.println("C - характеристики");
        System.out.println("Q - выход в меню");
        System.out.println();

        runGameLoop(gameController);
    }


    private void loadGame() {
        System.out.println("=== ЗАГРУЗКА ИГРЫ ===");

        if (!SaveManager.hasCurrentSession()) {
            System.out.println("Нет сохраненной игры.");
            System.out.println();
            return;
        }

        try {
            this.session = SaveManager.loadCurrentSession();
            GameController gameController = new GameController(session);
            System.out.println("Игра загружена! Уровень: " + session.getCurrentLevelNumber());
            System.out.println();

            runGameLoop(gameController);

        } catch (IOException e) {
            System.out.println("Ошибка загрузки: " + e.getMessage());
            System.out.println();
        }
    }

    private void showLeaderboard() {
        System.out.println("=== ТАБЛИЦА ЛИДЕРОВ ===");

        try {
            List<Statistics> leaderboard = SaveManager.getLeaderboard();

            if (leaderboard.isEmpty()) {
                System.out.println("Статистика пока пуста.");
            } else {
                System.out.println("Место | Сокровища | Уровень | Враги | Еда | Эликсиры | Свитки");
                System.out.println("---------------------------------------------------------------");

                for (int i = 0; i < Math.min(10, leaderboard.size()); i++) {
                    Statistics s = leaderboard.get(i);
                    System.out.printf("%5d | %9d | %7d | %5d | %3d | %8d | %6d%n",
                            i + 1, s.getTreasuresCollected(), s.getLevelReached(),
                            s.getEnemiesDefeated(), s.getFoodEaten(),
                            s.getElixirsDrunk(), s.getScrollsRead());
                }
            }
        } catch (IOException e) {
            System.out.println("Ошибка загрузки статистики: " + e.getMessage());
        }

        System.out.println();
    }


    private void runGameLoop(GameController gameController) {
        gameController.startGame();

        while (gameController.getSession().getGameState() == GameState.PLAYING ||
                gameController.getSession().getGameState() == GameState.PAUSE) {

            System.out.print("Введите команду: ");
            String input = scanner.nextLine();

            if (!input.isEmpty()) {
                gameController.handleInput(input.charAt(0));
            }

            if (gameController.getSession().getPlayer().getCurrentHealth() <= 0) {
                gameController.endGame(false);
                break;
            }

            if (gameController.getSession().getGameState() == GameState.MENU) {
                break;
            }
        }

        if (gameController.getSession().getGameState() == GameState.GAMEOVER ||
                gameController.getSession().getGameState() == GameState.GAMEWON) {
            handleGameEnd(gameController);
        }
    }

    private void handleGameEnd(GameController gameController) {
        boolean won = gameController.getSession().getGameState() == GameState.GAMEWON;

        System.out.println(won ? "\n=== ПОБЕДА! ===" : "\n=== ИГРА ОКОНЧЕНА ===");
        System.out.println("Ваша статистика:");
        Statistics stats = gameController.getSession().getStatistics();
        System.out.println("Достигнутый уровень: " + stats.getLevelReached());
        System.out.println("Собрано сокровищ: " + stats.getTreasuresCollected());
        System.out.println("Врагов побеждено: " + stats.getEnemiesDefeated());
        System.out.println();

        System.out.println("r - Начать заново");
        System.out.println("m - Главное меню");
        System.out.print("Выберите опцию: ");

        String input = scanner.nextLine();
        switch (input.trim().toLowerCase()) {
            case "r" -> startNewGame();
            case "m" -> {}
            default -> System.out.println("Возврат в главное меню...\n");
        }
    }

    private void exitGame() {
        System.out.println("Выход из игры...");

        if (session != null &&
                (session.getGameState() == GameState.PLAYING ||
                        session.getGameState() == GameState.PAUSE)) {
            try {
                SaveManager.saveCurrentSession(session);
                System.out.println("Прогресс сохранен.");
            } catch (IOException e) {
                System.out.println("Не удалось сохранить прогресс: " + e.getMessage());
            }
        }

        running = false;
        scanner.close();
    }
    //debug
    public void run() {
        showMainMenu();
    }

}