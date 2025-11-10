package reneakar.model.entities;

import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.Position;

import java.util.ArrayList;
import java.util.List;



public class Corridor {
    List<Cell> cells;


    public Corridor(Position start, Position end, boolean isHorizontal) {
        this.cells = new ArrayList<>();
        createCorridor(start, end, isHorizontal);
    }

    public void createCorridor(Position start, Position end, boolean isHorizontal) {
        if (isHorizontal) createHorizontalCorridor(start, end);
        else createVerticalCorridor(start, end);
    }

    public void createHorizontalCorridor(Position start, Position end) {
        int startX = start.getX();
        int endX = end.getX();
        int startY = start.getY();
        int endY = end.getY();

        int dx = Integer.compare(endX, startX);
        int dy = Integer.compare(endY, startY);

        int distanceX = Math.abs(endX - startX);
        int midX = distanceX / 2;

        for (int x = startX; x != startX + midX * dx + dx; x += dx) {
            Position pos = new Position(x, startY);
            if (!pos.equals(start) && !pos.equals(end)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }

        int currentX = startX + midX * dx;

        for (int y = startY; y != endY + dy; y += dy) {
            Position pos = new Position(currentX, y);
            if (!pos.equals(start) && !pos.equals(end) && (y != startY)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }

        for (int x = currentX; x != endX + dx; x += dx) {
            Position pos = new Position(x, endY);
            if (!pos.equals(start) && !pos.equals(end) && (x != currentX)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }
    }

    public void createVerticalCorridor(Position start, Position end) {
        int startX = start.getX();
        int endX = end.getX();
        int startY = start.getY();
        int endY = end.getY();

        int dx = Integer.compare(endX, startX);
        int dy = Integer.compare(endY, startY);

        int distanceY = Math.abs(endY - startY);
        int midY = distanceY / 2;

        for (int y = startY; y != startY + midY * dy + dy; y += dy) {
            Position pos = new Position(startX, y);
            if (!pos.equals(start) && !pos.equals(end)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }

        int currentY = startY + midY * dy;

        for (int x = startX; x != endX + dx; x += dx) {
            Position pos = new Position(x, currentY);
            if (!pos.equals(start) && !pos.equals(end) && (x != startX)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }

        for (int y = currentY; y != endY + dy; y += dy) {
            Position pos = new Position(endX, y);
            if (!pos.equals(start) && !pos.equals(end) && (y != currentY)) {
                cells.add(new Cell(CellType.CORRIDOR, pos));
            }
        }
    }




    public List<Cell> getCells() {
        return new ArrayList<>(cells);
    }

}
