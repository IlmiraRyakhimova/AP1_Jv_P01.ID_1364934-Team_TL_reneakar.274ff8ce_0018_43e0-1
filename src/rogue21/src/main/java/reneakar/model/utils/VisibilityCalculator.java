package reneakar.model.utils;


import reneakar.model.entities.Cell;
import reneakar.model.valueobjects.Position;
import java.util.HashSet;
import java.util.Set;

public class VisibilityCalculator {
    private static final int VISION_RADIUS = 8; // Радиус видимости

    // Ray Casting для определения видимых клеток
    public static Set<Position> calculateVisibleCells(Cell[][] grid, Position playerPos) {
        Set<Position> visible = new HashSet<>();

        // Проверяем все углы в радиусе видимости
        for (int angle = 0; angle < 360; angle += 2) {
            castRay(grid, playerPos, angle, VISION_RADIUS, visible);
        }

        return visible;
    }

    // Бросаем луч под определенным углом
    private static void castRay(Cell[][] grid, Position start, int angle, int maxDistance, Set<Position> visible) {
        double radians = Math.toRadians(angle);
        double dx = Math.cos(radians);
        double dy = Math.sin(radians);

        double x = start.x();
        double y = start.y();

        for (int i = 0; i < maxDistance; i++) {
            x += dx;
            y += dy;

            Position current = new Position((int)Math.round(x), (int)Math.round(y));

            // Проверяем границы
            if (current.x() < 0 || current.x() >= grid[0].length ||
                    current.y() < 0 || current.y() >= grid.length) {
                break;
            }

            visible.add(current);

            // Луч останавливается на стене
            if (!grid[current.y()][current.x()].isPassable()) {
                break;
            }
        }
    }

    // Проверяем, находится ли игрок в комнате
    public static boolean isInRoom(Cell[][] grid, Position playerPos) {
        // Комната определяется наличием стен вокруг
        int wallCount = 0;
        int[][] directions = {{-1,0}, {1,0}, {0,-1}, {0,1}};

        for (int[] dir : directions) {
            int x = playerPos.x() + dir[0];
            int y = playerPos.y() + dir[1];

            if (x >= 0 && x < grid[0].length && y >= 0 && y < grid.length) {
                if (!grid[y][x].isPassable()) {
                    wallCount++;
                }
            }
        }

        return wallCount >= 2; // Если 2+ стены рядом, вероятно комната
    }

    // Определяем все клетки в текущей комнате
    public static Set<Position> getRoomCells(Cell[][] grid, Position playerPos) {
        Set<Position> room = new HashSet<>();
        Set<Position> visited = new HashSet<>();
        floodFill(grid, playerPos, room, visited);
        return room;
    }

    // Flood fill для поиска всех клеток комнаты
    private static void floodFill(Cell[][] grid, Position pos, Set<Position> room, Set<Position> visited) {
        if (visited.contains(pos)) return;

        if (pos.x() < 0 || pos.x() >= grid[0].length ||
                pos.y() < 0 || pos.y() >= grid.length) return;

        Cell cell = grid[pos.y()][pos.x()];

        visited.add(pos);

        if (!cell.isPassable()) return; // Стена

        room.add(pos);

        // Рекурсивно проверяем соседей
        floodFill(grid, new Position(pos.x() - 1, pos.y()), room, visited);
        floodFill(grid, new Position(pos.x() + 1, pos.y()), room, visited);
        floodFill(grid, new Position(pos.x(), pos.y() - 1), room, visited);
        floodFill(grid, new Position(pos.x(), pos.y() + 1), room, visited);
    }
}
