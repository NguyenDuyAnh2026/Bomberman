package core;

import java.util.List;
import entities.Bomber;
import entities.Enemy;
import entities.FinalBoss;
import world.GameMap;

/** Checks the condition for leaving a level and entering the portal. */
final class LevelProgressionSystem {
    private LevelProgressionSystem() { }

    static boolean canAdvance(int level, int maxLevel, List<Enemy> enemies,
            FinalBoss boss, Bomber player, GameMap map) {
        boolean bossDefeated = level == maxLevel
                ? boss != null && boss.isDefeated()
                : boss == null || boss.isDefeated();
        return enemies.isEmpty() && bossDefeated
                && player.col == map.portalCol()
                && player.row == map.portalRow();
    }
}
