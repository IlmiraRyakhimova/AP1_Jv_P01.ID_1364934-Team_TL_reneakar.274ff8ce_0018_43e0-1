package reneakar.model.entities.enemies.algorithms;
import reneakar.model.entities.Cell;
import java.util.List;

public class Graph {
    List<Cell> cells;

    public Graph(List<Cell> cells) {
        this.cells = cells;
    }

    public List<Cell> BFSFrom(Cell from) {

    }

    public int shortestPathFromTo(Cell from, Cell to) {
        List<Cell> BFS = this.BFSFrom(from);

    }
}
