package reneakar.datalayer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import reneakar.model.GameSession;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SaveManager {
    private static final String SAVE_DIR = "saves/";
    private static final String CURRENT_SAVE_FILE = "current_session.json";
    private static final String STATISTICS_FILE = "statistics.json";
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    static {
        try {
            Files.createDirectories(Paths.get(SAVE_DIR));
        } catch (IOException e) {
            System.err.println("Не удалось создать директорию сохранений: " + e.getMessage());
        }
    }

    public static void saveCurrentSession(GameSession session) throws IOException {
        String json = gson.toJson(session);
        Files.writeString(Path.of(SAVE_DIR + CURRENT_SAVE_FILE), json);
    }

    public static GameSession loadCurrentSession() throws IOException {
        String json = Files.readString(Path.of(SAVE_DIR + CURRENT_SAVE_FILE));
        return gson.fromJson(json, GameSession.class);
    }

    public static boolean hasCurrentSession() {
        return Files.exists(Path.of(SAVE_DIR + CURRENT_SAVE_FILE));
    }

    public static void saveStatistics(Statistics stats) throws IOException {
        List<Statistics> allStats = loadAllStatistics();
        allStats.add(stats);

        String json = gson.toJson(allStats);
        Files.writeString(Path.of(SAVE_DIR + STATISTICS_FILE), json);
    }

    public static List<Statistics> loadAllStatistics() throws IOException {
        Path path = Path.of(SAVE_DIR + STATISTICS_FILE);
        if (!Files.exists(path)) {
            return new ArrayList<>();
        }

        String json = Files.readString(path);
        Statistics[] statsArray = gson.fromJson(json, Statistics[].class);
        return statsArray != null ? new ArrayList<>(List.of(statsArray)) : new ArrayList<>();
    }

    public static List<Statistics> getLeaderboard() throws IOException {
        List<Statistics> stats = loadAllStatistics();
        stats.sort(Comparator.comparingInt(Statistics::getTreasuresCollected).reversed());
        return stats;
    }

    public static void deleteCurrentSession() {
        try {
            Files.deleteIfExists(Path.of(SAVE_DIR + CURRENT_SAVE_FILE));
        } catch (IOException e) {
            System.err.println("Не удалось удалить сохранение: " + e.getMessage());
        }
    }

    public static class Statistics {
        private int treasuresCollected;
        private int levelReached;
        private int enemiesDefeated;
        private int foodEaten;
        private int elixirsDrunk;
        private int scrollsRead;
        private int damageDealt;
        private int damageTaken;
        private int cellsWalked;
        private long timestamp;

        public Statistics() {
            this.timestamp = System.currentTimeMillis();
        }

        // Геттеры и сеттеры
        public int getTreasuresCollected() { return treasuresCollected; }
        public void setTreasuresCollected(int treasuresCollected) { this.treasuresCollected = treasuresCollected; }

        public int getLevelReached() { return levelReached; }
        public void setLevelReached(int levelReached) { this.levelReached = levelReached; }

        public int getEnemiesDefeated() { return enemiesDefeated; }
        public void setEnemiesDefeated(int enemiesDefeated) { this.enemiesDefeated = enemiesDefeated; }

        public int getFoodEaten() { return foodEaten; }
        public void setFoodEaten(int foodEaten) { this.foodEaten = foodEaten; }

        public int getElixirsDrunk() { return elixirsDrunk; }
        public void setElixirsDrunk(int elixirsDrunk) { this.elixirsDrunk = elixirsDrunk; }

        public int getScrollsRead() { return scrollsRead; }
        public void setScrollsRead(int scrollsRead) { this.scrollsRead = scrollsRead; }

        public int getDamageDealt() { return damageDealt; }
        public void setDamageDealt(int damageDealt) { this.damageDealt = damageDealt; }

        public int getDamageTaken() { return damageTaken; }
        public void setDamageTaken(int damageTaken) { this.damageTaken = damageTaken; }

        public int getCellsWalked() { return cellsWalked; }
        public void setCellsWalked(int cellsWalked) { this.cellsWalked = cellsWalked; }

        public long getTimestamp() { return timestamp; }
    }
}
