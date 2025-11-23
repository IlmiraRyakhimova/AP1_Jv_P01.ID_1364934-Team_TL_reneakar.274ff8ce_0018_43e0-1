package reneakar.model.services.levelgenerator.generators;

import static reneakar.model.utils.RogueUtils.toAbsolute;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.entities.enemies.*;
import reneakar.model.enums.EnemyType;
import reneakar.model.utils.RogueUtils;
import reneakar.model.valueobjects.Position;

/**
 * Генератор врагов для комнат уровня. Размещает 1-2 врагов в каждой комнате (кроме стартовой).
 * Сложность врагов зависит от индекса комнаты и уровня подземелья.
 */
public class EnemyGenerator {
  private final Random random = new Random();

  /**
   * Генерирует врагов во всех комнатах кроме стартовой
   *
   * @param sectors список секторов с комнатами
   * @param startRoom стартовая комната (где появляется игрок)
   * @param dungeonLevel уровень подземелья (для балансировки сложности)
   * @return список всех сгенерированных врагов
   */
  public List<Enemy> generateEnemies(List<Sector> sectors, Room startRoom, int dungeonLevel) {
    List<Enemy> allEnemies = new ArrayList<>();

    for (int i = 0; i < sectors.size(); i++) {
      Sector sector = sectors.get(i);
      Room room = sector.getRoom();

      // ПРОПУСКАЕМ стартовую комнату - там игрок!
      if (room == startRoom) continue;

      // Генерируем 1-2 врагов на комнату (из code-sample)
      int enemiesCount = 1 + random.nextInt(2); // 1 или 3

      for (int j = 0; j < enemiesCount; j++) {
        // Получаем случайную свободную позицию
        Position enemyPosition = RogueUtils.getRandomEmptyCellPosition(room);
        Position absEnemyPosition = toAbsolute(sectors, room, enemyPosition);
        // Определяем тип врага по сложности
        EnemyType enemyType = selectEnemyByDifficulty(dungeonLevel);

        // Создаем врага соответствующего типа
        Enemy enemy = createEnemy(enemyType, absEnemyPosition);
        allEnemies.add(enemy);
      }
    }

    return allEnemies;
  }

  /**
   * Определяет тип врага на основе индекса комнаты и уровня подземелья. Чем дальше комната и выше
   * уровень - тем сильнее враг. Логика из code-sample/rogue_sample/domain/generation/generation.c
   */
  private EnemyType selectEnemyByDifficulty(int dungeonLevel) {
    Random rd = new Random();

    int possibleEnemyTypeCount, enemyType;

    // Балансировка в зависимости от уровня
    if (dungeonLevel <= 2) return EnemyType.ZOMBIE;

    if (dungeonLevel <= 4) possibleEnemyTypeCount = 2;
    else if (dungeonLevel <= 6) possibleEnemyTypeCount = 3;
    else if (dungeonLevel <= 8) possibleEnemyTypeCount = 4;
    else possibleEnemyTypeCount = 5;

    enemyType = rd.nextInt(possibleEnemyTypeCount) + 1;

    return getEnemyType(enemyType);
  }

  private EnemyType getEnemyType(int enemyTypeCount) {
    return switch (enemyTypeCount) {
      case 2 -> EnemyType.VAMPIRE;
      case 3 -> EnemyType.GHOST;
      case 4 -> EnemyType.OGRE;
      case 5 -> EnemyType.SNAKEMAGE;
      default -> EnemyType.ZOMBIE;
    };
  }

  /** Создает конкретный экземпляр врага по типу. Маппинг EnemyType → класс врага */
  private Enemy createEnemy(EnemyType type, Position position) {
    return switch (type) {
      case ZOMBIE -> new Zombie(position);
      case VAMPIRE -> new Vampire(position);
      case GHOST -> new Ghost(position);
      case OGRE -> new Ogre(position);
      case SNAKEMAGE -> new SnakeMage(position);
    };
  }
}
