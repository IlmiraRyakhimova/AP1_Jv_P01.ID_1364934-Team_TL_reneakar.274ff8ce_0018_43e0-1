package reneakar.model.entities.items;

import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.enums.CharType;
import reneakar.model.enums.ItemSubType;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;

import java.util.concurrent.ThreadLocalRandom;


// может стоит добавить метод cancelUse который будет откатывать назад действие элексира
// может стоит добавить поле отвечающее за время работы эликсира
// соответственно добавить метод для уменьшение таймера работы эликсира
// добавить поле которое указывает какую характеристику мы изменили

public class Elixir extends Item implements UsableItem {

    int tempMaxHealthEffect;
    int tempAgilityEffect;
    int tempStrengthEffect;

    CharType tempType;
    int duration;

    public Elixir(Position position, ItemSubType subType, int tempMaxHealthEffect, int tempAgilityEffect, int tempStrengthEffect) {
        super(position, ItemType.ELIXIR, subType);
        this.tempMaxHealthEffect = tempMaxHealthEffect;
        this.tempAgilityEffect = tempAgilityEffect;
        this.tempStrengthEffect = tempStrengthEffect;
        this.duration = 0; // временно
        // TODO: this.tempType
        // может быть примерно так:
        // this.duration = MINIMAL_ELIXIR_DURATION
    }

    public int getTempMaxHealthEffect() {
        return tempMaxHealthEffect;
    }

    public int getTempAgilityEffect() {
        return tempAgilityEffect;
    }

    public int getTempStrengthEffect() {
        return tempStrengthEffect;
    }

    @Override
    public boolean canUse(Player player) {
        return duration > 0 && tempType != null;
    }

    @Override
    public void use(Player player) {
        CharType[] characteristics = CharType.values();
        int index = ThreadLocalRandom.current().nextInt(characteristics.length);
        tempType = characteristics[index];
        switch (characteristics[index]) {
            case MAXHEALTH: {
                player.setMaxHealth(player.getMaxHealth() + tempMaxHealthEffect);
                player.setCurrentHealth(player.getCurrentHealth() + tempMaxHealthEffect);
            }
            case AGILITY: {
                player.setAgility(player.getAgility() + tempAgilityEffect);
            }
            case STRENGTH: {
                player.setStrength(player.getStrength() + tempStrengthEffect);
            }
        }
    }

    // примерная реализация
    public void cancelUse(Player player) {
        switch (tempType) {
            case MAXHEALTH: {
                player.setMaxHealth(player.getMaxHealth() - tempMaxHealthEffect);
                player.setCurrentHealth(player.getCurrentHealth() - tempMaxHealthEffect);
                if (player.getCurrentHealth() <= 0) {
                    // отдельная переменная для minimal health
                    player.setCurrentHealth(1);
                }
            }
            case AGILITY: {
                player.setAgility(player.getAgility() - tempAgilityEffect);
            }
            case STRENGTH: {
                player.setStrength(player.getStrength() - tempStrengthEffect);
            }
        }
        tempType = null;
        duration = 0;
    }
}
