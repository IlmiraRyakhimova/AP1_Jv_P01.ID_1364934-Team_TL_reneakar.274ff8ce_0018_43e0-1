package reneakar.model.entities;

import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.items.Item;
import reneakar.model.enums.CellType;
import reneakar.model.valueobjects.DoorInfo;
import reneakar.model.valueobjects.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Level {

    private int WIDTH = 80;
    private int HEIGHT = 24;
    private int levelNumber;
   private List<Room> rooms;
   private List<Corridor> corridors;
   private List <Enemy> enemies;
   private List <Item> items;
   private Cell[][] grid;


   public Level(int levelNumber) {
       this.levelNumber = levelNumber;

       this.rooms = new ArrayList<>();
       this.corridors = new ArrayList<>();
       this.enemies = new ArrayList<>();
       this.items = new ArrayList<>();
       this.grid = new Cell[HEIGHT][WIDTH];

       generateLevel();
   }

    public Cell[][] getGrid() {
        return grid;
    }

    private static final int MIN_ROOM_WIDTH = 4;
    private static final int MIN_ROOM_HEIGHT = 4;

   public void generateLevel() {
       for (int y = 0; y < HEIGHT; y++) {
           for (int x = 0; x < WIDTH; x++) {
                grid[y][x] = new Cell(CellType.LEVELFLOOR, new Position(x, y));
           }
       }

       int sectorWidth = WIDTH / 3;
       int sectorHeight = HEIGHT / 3;

       for (int row = 0; row < 3; row++) {
           for (int col = 0; col < 3; col++) {
               int startX = col * sectorWidth;
               int startY = row * sectorHeight;

               Room room = generateRoomInSector(startX, startY, sectorWidth, sectorHeight);

               rooms.add(room);
               applyRoomToGrid(room);

           }
       }
       generateCorridors();
   }

    private Room generateRoomInSector(int sectorStartX, int sectorStartY, int sectorWidth, int sectorHeight) {

       int maxRoomWidth = sectorWidth - 2;
       int maxRoomHeight = sectorHeight - 2;

        Random random = new Random();
        int roomWidth = random.nextInt(MIN_ROOM_WIDTH, maxRoomWidth + 1);

        int roomHeight = random.nextInt(MIN_ROOM_HEIGHT, maxRoomHeight + 1);

       int availableX = sectorWidth - roomWidth - 1;
       int availableY = sectorHeight - roomHeight - 1;

       int offsetX = 1 + (availableX > 0 ? random.nextInt(availableX) : 0);
       int offsetY = 1 + (availableY > 0 ? random.nextInt(availableY) : 0);

       Position topLeft = new Position(sectorStartX + offsetX, sectorStartY + offsetY);

        return new Room(topLeft, roomWidth, roomHeight);

    }

    private void applyRoomToGrid(Room room) {
       for (Cell roomCell : room.getCells()) {
           Position pos = roomCell.getPosition();
           if (pos.getX() < WIDTH && pos.getY() < HEIGHT) {
               grid[pos.getY()][pos.getX()] = roomCell;
           }
       }
    }

    private DoorInfo findDoorPosition(Room room, Room otherRoom) {
        int topLeftX = room.getTopLeft().getX();
        int right = topLeftX + room.getWidth() - 1;
        int topLeftY = room.getTopLeft().getY();
        int bottom = topLeftY + room.getHeight() - 1;

        int otherTopLeftX = otherRoom.getTopLeft().getX();
        int otherRight = otherTopLeftX + otherRoom.getWidth() - 1;
        int otherTopLeftY = otherRoom.getTopLeft().getY();

        boolean otherIsRight = otherTopLeftX > right;
        boolean otherIsLeft = otherRight < topLeftX;
        boolean otherIsBelow = otherTopLeftY > bottom;

        Random random = new Random();

        if (otherIsRight) {
            int doorY = topLeftY + 1 + random.nextInt(room.getHeight() - 2);
            Position doorPos = new Position (right, doorY);
            return new DoorInfo(doorPos, true);
        } else if (otherIsLeft) {
            int doorY = topLeftY + 1 + random.nextInt(room.getHeight() - 2);
            Position doorPos = new Position(topLeftX, doorY);
            return new DoorInfo(doorPos, true);
        } else if (otherIsBelow) {

            int doorX = topLeftX + 1 + random.nextInt(room.getWidth() - 2);
            Position doorPos = new Position(doorX, bottom);
            return new DoorInfo(doorPos, false);
        } else {
            int doorX = topLeftX + 1 + random.nextInt(room.getWidth() - 2);
            Position doorPos = new Position(doorX, topLeftY);
            return new DoorInfo(doorPos, false);
        }

    }


    private void applyCorridorToGrid(Corridor corridor) {
        for (Cell corridorCell : corridor.getCells()) {
            Position pos = corridorCell.getPosition();
            if (pos.getX() >= 0 && pos.getX() < WIDTH && pos.getY() >= 0 && pos.getY() < HEIGHT) {
                Cell currentCell = grid[pos.getY()][pos.getX()];
                if (currentCell.getType() == CellType.LEVELFLOOR) {
                    grid[pos.getY()][pos.getX()] = corridorCell;
                }
            }
        }
    }
    private void connectTwoRooms(Room roomA, Room roomB) {
        DoorInfo doorAInfo = findDoorPosition(roomA, roomB);
        Position doorA = doorAInfo.getPosition();
        DoorInfo doorBInfo = findDoorPosition(roomB, roomA);
        Position doorB = doorBInfo.getPosition();
        if (!roomA.getDoorPositions().contains(doorA)) {
            roomA.addDoor(doorA);
        }
        if (!roomB.getDoorPositions().contains(doorB)) {
            roomB.addDoor(doorB);
        }
        boolean isHorizontal = doorAInfo.isHorizontal() || doorBInfo.isHorizontal();
        Corridor corridor = new Corridor(doorA, doorB, isHorizontal);
        corridors.add(corridor);
        applyCorridorToGrid(corridor);
    }


    private void generateCorridors() {
        connectTwoRooms(rooms.get(0), rooms.get(1));
        connectTwoRooms(rooms.get(1), rooms.get(2));
        connectTwoRooms(rooms.get(3), rooms.get(4));
        connectTwoRooms(rooms.get(4), rooms.get(5));
        connectTwoRooms(rooms.get(6), rooms.get(7));
        connectTwoRooms(rooms.get(7), rooms.get(8));
        connectTwoRooms(rooms.get(0), rooms.get(3));
        connectTwoRooms(rooms.get(3), rooms.get(6));
        connectTwoRooms(rooms.get(2), rooms.get(5));
        connectTwoRooms(rooms.get(5), rooms.get(8));

        int[][]roomPairs = {{1, 4}, {4, 7}};
        Random random = new Random();
        int[] roomPair = roomPairs[random.nextInt(2)];
        connectTwoRooms(rooms.get(roomPair[0]), rooms.get(roomPair[1]));
    }

    public void printLevel() {
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                char symbol = switch (grid[y][x].getType()) {
                    case WALL -> '#';
                    case ROOMFLOOR -> '.';
                    case DOOR -> '+';
                    case CORRIDOR -> '*';
                    case LEVELFLOOR -> ' ';
                    default -> '?';
                };
                System.out.print(symbol);
            }
            System.out.println();
        }
    }
}
