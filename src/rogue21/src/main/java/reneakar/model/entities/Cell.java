package reneakar.model.entities;

import reneakar.model.entities.items.Item;
import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

public class Cell {
    private CellType type;
    private Position position;
    private Character occupant;
    private Item item;

    public Cell(CellType type, Position position) {
        this.type = type;
        this.position = position;
    }

    public boolean isPassable() {
        return type != CellType.WALL && occupant == null;
    }

    public boolean hasItem() {
        return item != null;
    }

    public boolean hasOccupant() {
        return occupant != null;
    }

    public CellType getType() {
        return type;
    }

    public void setType(CellType newType) {
        this.type = newType;
    }

    public Position getPosition() {
        return position;
    }

    public Character getOccupant() {
        return occupant;
    }

    public void setOccupant(Character newOccupant) {
        this.occupant = newOccupant;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item newItem) {
        this.item = newItem;
    }

    public boolean isNeighborsWith(Cell other) {
        return this.getPosition().isNeighborsWith(other.getPosition());
    }
}
