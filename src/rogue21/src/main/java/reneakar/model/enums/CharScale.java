package reneakar.model.enums;

public enum CharScale {
    LOW(10),
    MEDIUM(50),
    HIGH(100);

    private final int scale;

    CharScale(int scale) {
        this.scale = scale;
    }

    public int getScale() {
        return scale;
    }
}
