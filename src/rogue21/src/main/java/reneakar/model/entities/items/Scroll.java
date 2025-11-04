package reneakar.model.entities.items;

import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.enums.ItemSubType;
import reneakar.model.enums.ItemType;
import reneakar.model.enums.CharType;
import reneakar.model.valueobjects.Position;

import java.util.concurrent.ThreadLocalRandom;

public class Scroll extends Item implements UsableItem {
    private int maxHealthEffect;
    private int agilityEffect;
    private int strengthEffect;

    public Scroll(Position position, ItemSubType subType, int maxHealthEffect, int agilityEffect, int strengthEffect) {
        super(position, ItemType.SCROLL, subType);
        this.maxHealthEffect = maxHealthEffect;
        this.agilityEffect = agilityEffect;
        this.strengthEffect = strengthEffect;
    }

    public int getMaxHealthEffect() {
        return maxHealthEffect;
    }

    public int getAgilityEffect() {
        return agilityEffect;
    }

    public int getStrengthEffect() {
        return strengthEffect;
    }

    @Override
    public boolean canUse(Player player) {
        return true;
    }

    @Override
    public void use(Player player) {
        CharType[] characteristics = CharType.values();
        int index = ThreadLocalRandom.current().nextInt(characteristics.length);
        switch (characteristics[index]) {
            case MAXHEALTH: {
                player.setMaxHealth(player.getMaxHealth() + maxHealthEffect);
                player.setCurrentHealth(player.getCurrentHealth() + maxHealthEffect);
            }
            case AGILITY: {
                player.setAgility(player.getAgility() + agilityEffect);
            }
            case STRENGTH: {
                player.setStrength(player.getStrength() + strengthEffect);
            }
        }
    }
}
