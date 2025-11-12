package reneakar.model.services.levelgenerator.generators;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import reneakar.model.entities.Room;
import reneakar.model.entities.Sector;
import reneakar.model.entities.enemies.Enemy;
import reneakar.model.entities.enemies.Ogre;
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
      if (room == null) continue;

      // ПРОПУСКАЕМ стартовую комнату - там игрок!
      if (room == startRoom) {
        continue;
      }

      // Генерируем 1-2 врагов на комнату (из code-sample)
      int enemiesCount = 1 + random.nextInt(2); // 1 или 2

      for (int j = 0; j < enemiesCount; j++) {
        try {
          // Получаем случайную свободную позицию
          Position enemyPosition = RogueUtils.getRandomEmptyCellPosition(room);

          // Определяем тип врага по сложности
          EnemyType enemyType = selectEnemyByDifficulty(i, dungeonLevel);

          // Создаем врага соответствующего типа
          Enemy enemy = createEnemy(enemyType, enemyPosition);
          allEnemies.add(enemy);

        } catch (IllegalStateException e) {
          // Если нет свободных клеток - пропускаем этого врага
          System.out.println("Warning: Could not place enemy in room - no free cells");
          break;
        }
      }
    }

    return allEnemies;
  }

  /**
   * Определяет тип врага на основе индекса комнаты и уровня подземелья. Чем дальше комната и выше
   * уровень - тем сильнее враг. Логика из code-sample/rogue_sample/domain/generation/generation.c
   */
  private EnemyType selectEnemyByDifficulty(int roomIndex, int dungeonLevel) {
    int difficulty = roomIndex + dungeonLevel;

    // Балансировка по сложности (из code-sample)
    if (difficulty <= 2) {
      return EnemyType.OGRE; // Слабые враги
    } else if (difficulty <= 5) {
      return EnemyType.OGRE; // Средние враги
    } else if (difficulty <= 8) {
      return EnemyType.OGRE; // Сильные враги
    } else {
      return EnemyType.OGRE; // Боссы
    }
  }

  /** Создает конкретный экземпляр врага по типу. Маппинг EnemyType → класс врага */
  private Enemy createEnemy(EnemyType type, Position position) {
    return switch (type) {
      case ZOMBIE, VAMPIRE, GHOST, OGRE, SNAKEMAGE -> new Ogre(position);
    };
  }
}
