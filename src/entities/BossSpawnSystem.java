package entities;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import world.GameMap;

final class BossSpawnSystem {
    private BossSpawnSystem() { }

    static void summonFlameCasters(int col, int row, List<Enemy> enemies, List<FlameCaster> summonedFlameCasters) {
        summonedFlameCasters.clear();

        for (int i = 0; i < 2; i++) {
            int spawnCol = col - 1 + i * 4;
            int spawnRow = row + 1;

            FlameCaster caster = new FlameCaster(
                    spawnCol,
                    spawnRow
            );

            summonedFlameCasters.add(caster);
            enemies.add(caster);
        }
    }

    static void summonEnemies(int col, int row, Random random, 
            GameMap map,
            List<Enemy> enemies,
            int playerCol,
            int playerRow
    ) {
        summonRandomEnemy(col, row, random, map, enemies, playerCol, playerRow);
        summonRandomEnemy(col, row, random, map, enemies, playerCol, playerRow);
    }

    private static void summonRandomEnemy(int col, int row, Random random, 
            GameMap map,
            List<Enemy> enemies,
            int playerCol,
            int playerRow
    ) {
        int[] position = findSpawnPosition(
                col, row, random, map, enemies, playerCol, playerRow
        );

        if (position == null) return;

        if (random.nextBoolean()) {
            enemies.add(new Enemy(position[0], position[1]));
        } else {
            enemies.add(
                    new ChasingEnemy(position[0], position[1])
            );
        }
    }

    private static int[] findSpawnPosition(int col, int row, Random random, 
            GameMap map,
            List<Enemy> enemies,
            int playerCol,
            int playerRow
    ) {
        List<int[]> positions = new ArrayList<>();

        for (int r = row - 2; r <= row + 4; r++) {
            for (int c = col - 2; c <= col + 4; c++) {

                if (c >= col && c < col + 3
                        && r >= row && r < row + 3) {
                    continue;
                }

                if (!map.isWalkable(c, r)) continue;

                if (c == playerCol && r == playerRow) continue;

                boolean occupied = false;

                for (Enemy e : enemies) {
                    if (!e.dying && e.col == c && e.row == r) {
                        occupied = true;
                        break;
                    }
                }

                if (!occupied) {
                    positions.add(new int[]{c, r});
                }
            }
        }

        if (positions.isEmpty()) return null;

        return positions.get(
                random.nextInt(positions.size())
        );
    }

    static void castLightning(int col, int row, Random random, 
            GameMap map,
            List<LightningStrike> lightningStrikes
    ) {
        List<int[]> positions = new ArrayList<>();

        for (int r = 0; r < map.rows(); r++) {
            for (int c = 0; c < map.cols(); c++) {

                if (!map.isWalkable(c, r)) continue;

                if (c >= col && c < col + 3
                        && r >= row && r < row + 3) {
                    continue;
                }

                positions.add(new int[]{c, r});
            }
        }

        int count = Math.min(36, positions.size());

        for (int i = 0; i < count; i++) {
            int index = random.nextInt(positions.size());
            int[] p = positions.remove(index);

            lightningStrikes.add(
                    new LightningStrike(p[0], p[1])
            );
        }
    }
}
