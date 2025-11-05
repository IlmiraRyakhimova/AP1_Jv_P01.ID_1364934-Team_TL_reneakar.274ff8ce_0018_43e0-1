package reneakar.model.entities.enemies;

import reneakar.model.entities.Character;
import reneakar.model.enums.EnemyType;
import reneakar.model.valueobjects.Position;

public abstract class Enemy extends Character {
    private EnemyType type;
    private int hostility;

    public static final int MAX_MOVEMENTS = 10;

    public Enemy(EnemyType type, Position position, int currentHealth, int agility, int strength, int hostility) {
        super(position, currentHealth, agility, strength);
        this.type = type;
        this.hostility = hostility;
    }

    public int getHostility() {
        return hostility;
    }

    public void setHostility(int newHostility) {
        this.hostility = newHostility;
    }

    public EnemyType getType() {
        return type;
    }

    public void setType(EnemyType newType) {
        this.type = newType;
    }
}
