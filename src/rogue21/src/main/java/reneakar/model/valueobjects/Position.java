package reneakar.model.valueobjects;

import java.util.Objects;

public class Position {
    private final int x;
    private final int y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Position position = (Position) obj;
        return x == position.x && y == position.y;
    }

    public boolean isNeighborsWith(Position other) {
        int subX = this.getX() - other.getX();
        int subY = this.getY() - other.getY();
        return -1 <= subX && subX <= 1 && -1 <= subY && subY <= 1;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

}
