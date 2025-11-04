package reneakar.model.entities;

import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

import java.util.ArrayList;
import java.util.List;



public class Corridor {
    List<Cell> cells;

    public Corridor(Position start, Position end) {
        this.cells = new ArrayList<>();
        createCorridor(start, end);
    }

    public void createCorridor(Position start, Position end) {
        int startX = Math.min(start.getX(), end.getX());
        int endX = Math.max(start.getX(), end.getX());
        int startY = Math.min(start.getY(), end.getY());
        int endY = Math.max(start.getY(), end.getY());

        for (int x = startX; x <= endX; x++) {
            Position pos = new Position(x, start.getY());
            if (!pos.equals(start) && !pos.equals(end)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }

        for (int y = startY; y <= endY; y++) {
            Position pos = new Position(end.getX(), y);
            if (!pos.equals(start) && !pos.equals(end)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }
    }

    public List<Cell> getCells() {
        return new ArrayList<>(cells);
    }

}
