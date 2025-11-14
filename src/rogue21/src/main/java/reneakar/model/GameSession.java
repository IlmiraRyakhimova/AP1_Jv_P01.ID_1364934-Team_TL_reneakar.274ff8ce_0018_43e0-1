package reneakar.model;

import reneakar.datalayer.SaveManager;
import reneakar.datalayer.Statistics;
import reneakar.model.entities.Level;
import reneakar.model.entities.Player;
import reneakar.model.enums.GameState;

public class GameSession {
    private Level currentLevel;
    private final Player player;
    private int currentLevelNumber;
    private GameState gameState;
    private Statistics statistics;

    public GameSession(Player player) {
        this.currentLevelNumber = 1;
        this.player = player;
        this.currentLevel = new Level(80, 22, currentLevelNumber);
        this.gameState = GameState.PLAYING;
        this.statistics = new Statistics();
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public Player getPlayer() {
        return player;
    }

    public int getCurrentLevelNumber() {
        return currentLevelNumber;
    }

    public GameState getGameState() {
        return gameState;
    }


    public void setGameState(GameState state) {
        this.gameState = state;
    }

    public Statistics getStatistics() { return statistics; }


    public void nextLevel() {
        currentLevelNumber++;
        currentLevel = new Level(80, 22, currentLevelNumber);
        statistics.setLevelReached(currentLevelNumber);
    }
}

