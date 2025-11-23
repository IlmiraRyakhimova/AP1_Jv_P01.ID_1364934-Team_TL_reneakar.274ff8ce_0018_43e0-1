package reneakar.datalayer;

public class Statistics {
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
    
    // Характеристики игрока на момент окончания сессии
    private int finalStrength;
    private int finalAgility;
    private int finalMaxHealth;

    public Statistics() {
        this.timestamp = System.currentTimeMillis();
    }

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
    
    public int getFinalStrength() { return finalStrength; }
    public void setFinalStrength(int finalStrength) { this.finalStrength = finalStrength; }
    
    public int getFinalAgility() { return finalAgility; }
    public void setFinalAgility(int finalAgility) { this.finalAgility = finalAgility; }
    
    public int getFinalMaxHealth() { return finalMaxHealth; }
    public void setFinalMaxHealth(int finalMaxHealth) { this.finalMaxHealth = finalMaxHealth; }
}
