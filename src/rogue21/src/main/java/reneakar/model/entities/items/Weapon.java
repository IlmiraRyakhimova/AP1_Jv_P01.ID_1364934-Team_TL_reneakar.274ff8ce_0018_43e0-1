package reneakar.model.entities.items;

import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.UsableItem;
import reneakar.model.enums.ItemSubType;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;

public class Weapon extends Item implements UsableItem {
    private int strengthBonus;
    private boolean isEquipped;

    public Weapon(Position position, ItemSubType subType, int strengthBonus, boolean isEquipped) {
        super(position, ItemType.WEAPON, subType);
        this.strengthBonus = strengthBonus;
        this.isEquipped = false;
    }

    public int getStrengthBonus() {
        return strengthBonus;
    }

    public boolean isEquipped() {
        return isEquipped;
    }

    @Override
    public boolean canUse(Player player) {
        return false;
    }

    // возможно нужен target
    @Override
    public void use(Player player) {
        // нужна формула

    }
}
