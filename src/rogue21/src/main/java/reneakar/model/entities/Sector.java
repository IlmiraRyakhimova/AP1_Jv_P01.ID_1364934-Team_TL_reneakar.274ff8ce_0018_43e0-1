package reneakar.model.entities;

import static java.lang.Math.abs;
import static java.lang.Math.min;

import java.util.Random;
import reneakar.model.valueobjects.Position;

public class Sector {
  private final Position start; // левый верхний угол (включительно)
  private final Position end; // правый нижний угол (включительно)
  private Room room;

  public Sector(Position start, Position end) {
    this.start = start;
    this.end = end;

    generateRoom();
  }

  private void generateRoom() {
    int sectorWidth = end.getX() - start.getX();
    int sectorHeight = end.getY() - start.getY();

    Random rd = new Random();

    int x1 = rd.nextInt(sectorWidth);
    int y1 = rd.nextInt(sectorHeight);
    int x2 = rd.nextInt(sectorWidth);
    int y2 = rd.nextInt(sectorHeight);

    Position start = new Position(min(x1, x2), min(y1, y2));
    int width = abs(x1 - x2);
    int height = abs(y1 - y2);

    this.room = new Room(start, width, height);
  }

  public Position getStart() {
    return start;
  }

  public Position getEnd() {
    return end;
  }

  public Room getRoom() {
    return room;
  }

  public void setRoom(Room room) {
    this.room = room;
  }

  public int getWidth() {
    return end.getX() - start.getX() + 1;
  }

  public int getHeight() {
    return end.getY() - start.getY() + 1;
  }

  public boolean contains(Position position) {
    return position.getX() >= start.getX()
        && position.getX() <= end.getX()
        && position.getY() >= start.getY()
        && position.getY() <= end.getY();
  }

  public Position getRandomPositionInside() {
    Random random = new Random();
    int x = start.getX() + random.nextInt(getWidth());
    int y = start.getY() + random.nextInt(getHeight());
    return new Position(x, y);
  }

  @Override
  public String toString() {
    return String.format(
        "Sector[%d,%d -> %d,%d]", start.getX(), start.getY(), end.getX(), end.getY());
  }
}
