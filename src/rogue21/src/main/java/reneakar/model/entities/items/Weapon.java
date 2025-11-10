package reneakar.model.entities.items;

import reneakar.model.entities.Player;
import reneakar.model.entities.behaviors.EquippableItem;
import reneakar.model.enums.ItemSubType;
import reneakar.model.enums.ItemType;
import reneakar.model.valueobjects.Position;

public class Weapon extends Item implements EquippableItem {
    private final int strengthBonus;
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
    public boolean canEquip(Player player) {
        return !isEquipped && player.getBackpack().getItems().contains(this);
    }

    @Override
    public void equip(Player player) {
        player.getBackpack().removeItem(this);
        if (player.getCurrentWeapon() != null) {
            unequip(player);
        }
        this.isEquipped = true;
        player.setCurrentWeapon(this);
    }

    @Override
    public void unequip(Player player) {
        this.isEquipped = false;
        player.setCurrentWeapon(null);
        if (!player.pickItem(this)) {
            // TODO: оружие падает на соседюнюю клетку
            //      пока не очень понятно как просовывать размеры комнат в обекты
        }
    }
}

