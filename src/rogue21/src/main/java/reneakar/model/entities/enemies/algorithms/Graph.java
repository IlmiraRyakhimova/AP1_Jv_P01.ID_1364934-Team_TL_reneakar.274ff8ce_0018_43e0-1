package reneakar.model.entities.enemies.algorithms;
import reneakar.model.entities.Cell;
import reneakar.model.valueobjects.Position;

import java.util.*;

public class Graph {
    private final List<Cell> cells;
    private final Hashtable<Cell, ArrayList<Cell>> graph =  new Hashtable<>();;;

    public Graph(List<Cell> cells) {
        this.cells = cells;
        for (Cell cell1 : cells) {
            for (Cell cell2 : cells) {
                if (cell1.isPassable() && cell2.isPassable() && cell1.isNeighbors(cell2)) {
                    graph.put(cell1, new ArrayList<>());
                    graph.get(cell1).add(cell2);
                }
            }
        }
    }

    public Hashtable<Cell, Integer> BFSFrom(Cell from) {
        Hashtable<Cell, Integer> distance = new Hashtable<>();;
        for (Cell cell : cells) {
            distance.put(cell, Integer.MAX_VALUE);
        }
        distance.put(from, 0);
        Queue<Cell> queue = new LinkedList<>();
        queue.add(from);
        while (!queue.isEmpty()) {
            Cell currentFrom = queue.poll();

            for (Cell currentTo : this.graph.get(currentFrom)) {
                if (distance.get(currentTo) > distance.get(currentFrom) + 1) {
                    distance.put(currentTo, distance.get(currentFrom) + 1);
                    queue.add(currentTo);
                }
            }
        }
        return distance;
    }

    public int shortestPathFromTo(Cell from, Cell to) {
        return this.BFSFrom(from).get(to);
    }
}
