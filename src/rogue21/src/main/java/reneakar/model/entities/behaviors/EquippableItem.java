package reneakar.model.entities.behaviors;

import reneakar.model.entities.Player;

public interface EquippableItem {
    boolean canEquip(Player player);
    void equip(Player player);
    void unequip(Player player);
}
