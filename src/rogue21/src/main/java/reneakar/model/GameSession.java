package reneakar.model;

import reneakar.datalayer.Statistics;
import reneakar.model.entities.Level;
import reneakar.model.entities.Player;
import reneakar.model.enums.GameState;

public class GameSession {
  private final Player player;
  private Level currentLevel;
  private int currentLevelNumber;
  private GameState gameState;
  private Statistics statistics;

  public GameSession() {
    this.currentLevelNumber = 1;
    this.currentLevel = new Level(80, 24, currentLevelNumber);
    this.player = currentLevel.getPlayer();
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

  public Statistics getStatistics() {
    return statistics;
  }

  public void nextLevel() {
    currentLevelNumber++;
    currentLevel = new Level(80, 22, currentLevelNumber);
    statistics.setLevelReached(currentLevelNumber);
  }
}
