package core;

import entities.Bomber;
import entities.ChasingEnemy;
import entities.Enemy;
import entities.FlameCaster;
import entities.FinalBoss;
import world.GameMap;
import world.MapLoader;

import java.util.ArrayList;
import java.util.List;

/** Builds the map and its initial actors from a level file. */
final class LevelLoaderSystem {
    private LevelLoaderSystem() {
    }

    static LevelData load(String filePath, int levelNumber) {
        char[][] tiles = MapLoader.loadMap(filePath);
        LevelData result = new LevelData(new GameMap(tiles, levelNumber));

        for (int row = 0; row < tiles.length; row++) {
            for (int col = 0; col < tiles[row].length; col++) {
                switch (tiles[row][col]) {
                    case 'P':
                        if (result.player != null) {
                            throw new IllegalArgumentException("Map có nhiều vị trí Player: " + filePath);
                        }
                        result.player = new Bomber(col, row);
                        result.playerStartCol = col;
                        result.playerStartRow = row;
                        break;
                    case 'E':
                        result.enemies.add(new Enemy(col, row));
                        break;
                    case 'C':
                        result.enemies.add(new ChasingEnemy(col, row));
                        break;
                    case 'F':
                        result.enemies.add(new FlameCaster(col, row));
                        break;
                    case 'D':
                        // Boss sprite occupies a 3x3 block in map4; create it once at the first tile.
                        if (result.finalBoss == null) {
                            result.finalBoss = new FinalBoss(col, row);
                        }
                        break;
                    default:
                        // Static map tiles are handled by GameMap.
                        break;
                }
            }
        }

        if (result.player == null) {
            throw new IllegalArgumentException("Map không có vị trí Player: " + filePath);
        }
        return result;
    }

    static final class LevelData {
        final GameMap map;
        final List<Enemy> enemies = new ArrayList<>();
        Bomber player;
        FinalBoss finalBoss;
        int playerStartCol;
        int playerStartRow;

        LevelData(GameMap map) {
            this.map = map;
        }
    }
}
