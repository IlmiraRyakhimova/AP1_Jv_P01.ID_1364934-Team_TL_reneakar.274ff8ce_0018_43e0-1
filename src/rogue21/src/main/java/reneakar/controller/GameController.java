package reneakar.controller;

import reneakar.model.entities.GameSession;
import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.EquippableItem;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.entities.items.Item;
import reneakar.model.enums.Directions;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;
import reneakar.model.enums.GameState;

import java.util.List;
import java.util.Scanner;

public class GameController {
    private final GameSession session;
    private final Scanner scanner = new Scanner(System.in);

    public GameController(GameSession session) {
        this.session = session;
    }

    public void startGame() {
        session.setGameState(GameState.PLAYING);
        session.getCurrentLevel().printLevel();
    }

    public void movePlayer(Position newPosition) {
        Player player = session.getPlayer();
        if (player.canMove(newPosition)) {
            player.move(newPosition);
        }
    }

    public void nextLevel() {
        session.nextLevel();
        session.getCurrentLevel().printLevel();
    }

    public void pauseGame() {
        session.setGameState(GameState.PAUSE);
    }

    public void resumeGame() {
        session.setGameState(GameState.PLAYING);
    }

    public void endGame(boolean won) {
        session.setGameState(won ? GameState.GAMEWON : GameState.GAMEOVER);
    }

    public void handleInput(char input) {
        switch (input) {
            case 'w' -> movePlayer(Directions.UP);
            case 'a' -> movePlayer(Directions.LEFT);
            case 's' -> movePlayer(Directions.DOWN);
            case 'd' -> movePlayer(Directions.RIGHT);
            case 'h' -> useItem(ItemType.WEAPON);
            case 'j' -> useItem(ItemType.FOOD);
            case 'k' -> useItem(ItemType.ELIXIR);
            case 'e' -> useItem(ItemType.SCROLL);
            default -> System.out.println("Неизвестная команда");
        }
    }

    private void movePlayer(Directions direction) {
        Player player = session.getPlayer();
        Position newPosition = direction.move(session.getPlayer().getPosition());
        if (player.canMove(newPosition)) {
            player.move(newPosition);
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
        int choice = scanner.nextInt();
        if (type == ItemType.WEAPON) {
            if (choice == 0) {
                session.getPlayer().setCurrentWeapon(null);
                System.out.println("Оружие снято.");
            } else if (choice >= 1 && choice <= items.size()) {
                Item item = items.get(choice - 1);
                ((EquippableItem) item).equip(session.getPlayer());
            }
        } else {
            if (choice >= 1 && choice <= items.size()) {
                Item item = items.get(choice - 1);
                ((UsableItem) item).use(session.getPlayer());
            }
        }
    }
}
