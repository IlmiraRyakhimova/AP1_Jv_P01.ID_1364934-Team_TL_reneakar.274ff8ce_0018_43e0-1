package reneakar.model.entities;

import java.util.ArrayList;
import java.util.List;
import reneakar.model.valueobjects.Position;

public class Corridor {
  List<Cell> cells;

  public Corridor(Position start, Position end) {
    this.cells = new ArrayList<>();
    createCorridor(start, end);
  }

  public void createCorridor(Position start, Position end) {
    // TODO: НУЖНО ПРАВИЛЬНО РЕАЛИЗОВАТЬ ЭТУ ФУНКЦИЮ И ТОГДА ВСЕ ДОЛЖНО ЗАРАБОТАТЬ
  }

  public List<Cell> getCells() {
    return new ArrayList<>(cells);
  }
}
