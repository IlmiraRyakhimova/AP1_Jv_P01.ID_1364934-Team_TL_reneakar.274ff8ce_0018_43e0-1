package reneakar.model.entities.items;

import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.enums.ItemSubType;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;

public class Elixir extends Item implements UsableItem {

    int tempMaxHealthEffect;
    int tempAgilityEffect;
    int tempStrengthEffect;

    public Elixir(Position position, ItemSubType subType, int tempMaxHealthEffect, int tempAgilityEffect, int tempStrengthEffect) {
        super(position, ItemType.ELIXIR, subType);
        this.tempMaxHealthEffect = tempMaxHealthEffect;
        this.tempAgilityEffect = tempAgilityEffect;
        this.tempStrengthEffect = tempStrengthEffect;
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
        return false;
    }

    @Override
    public void use(Player player) {

    }
}
