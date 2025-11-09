package reneakar.model.entities;

import reneakar.model.entities.items.Item;

import java.util.ArrayList;
import java.util.List;

public class Backpack {
    private final int capacity;
    private final List<Item> items;

    public Backpack(int capacity) {
        this.capacity = capacity;
        this.items = new ArrayList<>();
    }

    public boolean addItem(Item item) {
        if (items.size() < capacity) {
            items.add(item);
            return true;
        }
        return false;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public List<Item> getItems() {
        return new ArrayList<>(items);
    }

    public int getCapacity() {
        return capacity;
    }

    public int getSize() {
        return items.size();
    }

    public boolean isFull() {
        return items.size() >= capacity;
    }
}
