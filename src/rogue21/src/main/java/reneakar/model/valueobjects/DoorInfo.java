package reneakar.model.valueobjects;

public class DoorInfo {
    private Position position;
    private boolean isHorizontal;

    public DoorInfo(Position position, boolean isHorizontal) {
        this.position = position;
        this.isHorizontal = isHorizontal;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isHorizontal() {
        return isHorizontal;
    }
}
