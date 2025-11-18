package reneakar.model.services.levelgenerator.generators;

import static reneakar.model.utils.RogueUtils.getRandomEmptyCellPosition;
import static reneakar.model.utils.RogueUtils.toAbsolute;

import java.util.List;
import reneakar.model.entities.Player;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.valueobjects.Position;

public class PlayerSpawner {
  public Player spawnPlayer(List<Sector> sectors, Room startRoom) {
    Position spawnPosition = getRandomEmptyCellPosition(startRoom);

    Position absSpawnPosition = toAbsolute(sectors, startRoom, spawnPosition);

    return new Player(absSpawnPosition, 100, 100, 10, 15);
  }
}
