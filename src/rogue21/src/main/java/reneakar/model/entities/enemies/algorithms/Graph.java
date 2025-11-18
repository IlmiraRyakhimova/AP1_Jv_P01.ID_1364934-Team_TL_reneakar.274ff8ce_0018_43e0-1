package reneakar.model.entities.enemies.algorithms;
import reneakar.model.entities.Cell;

import java.util.*;

public class Graph {
    private final List<Cell> cells;
    private final Hashtable<Cell, ArrayList<Cell>> graph = new Hashtable<>();;

    public Graph(List<Cell> cells) {
        this.cells = cells;
        for (Cell cell1 : cells) {
            if (!cell1.isPassable()) continue;
            graph.put(cell1, new ArrayList<>());
            for (Cell cell2 : cells) {
                if (cell2.isPassable() && cell1.isNeighborsWith(cell2)) {
                    graph.get(cell1).add(cell2);
                }
            }
        }
    }

    public static class BFSResult {
        public final Hashtable<Cell, Integer> distance;
        public final Hashtable<Cell, Cell> parents;

        public BFSResult(Hashtable<Cell, Integer> distance, Hashtable<Cell, Cell> parents) {
            this.distance = distance;
            this.parents = parents;
        }
    }

    public BFSResult BFSFrom(Cell from) {
        Hashtable<Cell, Integer> distance = new Hashtable<>();
        Hashtable<Cell, Cell> parents = new Hashtable<>();
        for (Cell cell : cells) {
            distance.put(cell, Integer.MAX_VALUE);
            parents.put(cell, null);
        }
        distance.put(from, 0);
        Queue<Cell> queue = new LinkedList<>();
        queue.add(from);

        while (!queue.isEmpty()) {
            Cell current = queue.poll();

            for (Cell neighbor : graph.getOrDefault(current, new ArrayList<>())) {
                if (distance.get(neighbor) > distance.get(current) + 1) {
                    distance.put(neighbor, distance.get(current) + 1);
                    parents.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        return new BFSResult(distance, parents);
    }

    public int shortestPathFromTo(Cell from, Cell to) {
        BFSResult result = BFSFrom(from);
        return result.distance.get(to);
    }

    public List<Cell> getPath(Cell from, Cell to) {
        BFSResult result = BFSFrom(from);
        List<Cell> path = new ArrayList<>();
        if (result.distance.get(to) == Integer.MAX_VALUE) {
            return path; // путь не найден
        }
        for (Cell at = to; at != null; at = result.parents.get(at)) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }
}

