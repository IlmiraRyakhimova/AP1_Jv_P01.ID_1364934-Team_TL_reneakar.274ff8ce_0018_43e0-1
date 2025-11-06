package reneakar.model.services.levelgenerator.generators;

import static reneakar.model.enums.CellType.CORRIDOR;
import static reneakar.model.enums.CellType.NULL;

import java.util.List;
import reneakar.model.entities.Cell;
import reneakar.model.entities.Corridor;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.valueobjects.Position;

public class GridRasterizer {

  public Cell[][] initializeGrid(int width, int height) {
    Cell[][] grid = new Cell[height][width];
    for (int y = 0; y < height; ++y) {
      for (int x = 0; x < width; ++x) {
        grid[y][x] = new Cell(NULL, new Position(x, y));
      }
    }
    return grid;
  }

  public void applyRoomsAndDoors(Cell[][] grid, List<Sector> sectors) {
    int H = grid.length;
    int W = grid[0].length;

    for (Sector sec : sectors) {
      int startX = sec.getStart().getX();
      int startY = sec.getStart().getY();

      Room room = sec.getRoom();
      if (room == null) continue;

      List<Cell> cells = room.getCells();
      for (Cell cell : cells) {
        int x = startX + cell.getPosition().getX();
        int y = startY + cell.getPosition().getY();
        if (x >= 0 && x < W && y >= 0 && y < H) {
          grid[y][x].setType(cell.getType());
        }
      }
    }
  }

  public void applyCorridors(Cell[][] grid, List<Corridor> corridors) {
    for (Corridor corridor : corridors) {
      List<Cell> cells = corridor.getCells();
      for (Cell cell : cells) {
        Position cellPos = cell.getPosition();
        grid[cellPos.getY()][cellPos.getX()].setType(CORRIDOR);
      }
    }
  }
}
