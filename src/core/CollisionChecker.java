package core;

import entities.Bomb;
import entities.FinalBoss;
import world.GameMap;
import java.util.List;

/** Các kiểm tra va chạm và đường nhìn dùng chung trong game. */
public class CollisionChecker {

    public static boolean bombAt(List<Bomb> bombs, int col, int row) {
        for (Bomb bomb : bombs) {
            if (bomb.col == col && bomb.row == row) {
                return true;
            }
        }
        return false;
    }

    public static boolean bossAt(FinalBoss boss, int col, int row) {
        if (boss == null || boss.isDefeated()) {
            return false;
        }

        return col >= boss.getCol() && col < boss.getCol() + 3
                && row >= boss.getRow() && row < boss.getRow() + 3;
    }

    public static boolean hasClearLineOfSight(
            GameMap map, int startCol, int startRow, int targetCol, int targetRow) {
        if (startCol != targetCol && startRow != targetRow) {
            return false;
        }
        if (startCol == targetCol && startRow == targetRow) {
            return false;
        }

        int dx = Integer.signum(targetCol - startCol);
        int dy = Integer.signum(targetRow - startRow);
        int col = startCol + dx;
        int row = startRow + dy;

        while (col != targetCol || row != targetRow) {
            char tile = map.get(col, row);
            if (tile == '#' || tile == 'B') {
                return false;
            }
            col += dx;
            row += dy;
        }
        return true;
    }
}
