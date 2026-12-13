package core;

import entities.*;
import items.Pickup;
import utils.InputHandler;
import world.GameMap;
import java.util.List;

/** Xử lý điều khiển, di chuyển mượt và animation của người chơi. */
public final class PlayerMovementSystem {
    private PlayerMovementSystem() { }

    public static void update(double dt, GameMap map, Bomber player,
            InputHandler input, List<Bomb> bombs, FinalBoss finalBoss,
            List<Pickup> pickups) {

        // ===== DI CHUYỂN MƯỢT =====

        if (player.moveProgress < 1.0) {

            player.moveProgress += dt / player.moveSpeed;

            if (player.moveProgress > 1.0) {
                player.moveProgress = 1.0;
            }

            player.x = player.startX
                    + (player.col - player.startX)
                    * player.moveProgress;

            player.y = player.startY
                    + (player.row - player.startY)
                    * player.moveProgress;
        }

        if (player.moveProgress >= 1.0) {

            player.x = player.col;
            player.y = player.row;

            int dx = 0;
            int dy = 0;

            if (input.up()) {
                dy = -1;
            } else if (input.down()) {
                dy = 1;
            } else if (input.left()) {
                dx = -1;
            } else if (input.right()) {
                dx = 1;
            }

            if (dx != 0 || dy != 0) {

                int nx = player.col + dx;
                int ny = player.row + dy;

                if (map.isWalkable(nx, ny)
                        && !CollisionChecker.bombAt(bombs, nx, ny)
                        && !CollisionChecker.bossAt(finalBoss, nx, ny)) {

                    player.startX = player.x;
                    player.startY = player.y;

                    player.col = nx;
                    player.row = ny;

                    player.moveProgress = 0.0;

                    new PickupManager(player, pickups).collectAt(nx, ny);
                }
            }
        }

        // ===== ANIMATION NGƯỜI CHƠI =====

        boolean moving = player.moveProgress < 1.0;

        Bomber.Direction direction = Bomber.Direction.DOWN;

        if (moving) {

            double dx = player.col - player.startX;
            double dy = player.row - player.startY;

            if (dx > 0) {
                direction = Bomber.Direction.RIGHT;
            } else if (dx < 0) {
                direction = Bomber.Direction.LEFT;
            } else if (dy > 0) {
                direction = Bomber.Direction.DOWN;
            } else if (dy < 0) {
                direction = Bomber.Direction.UP;
            }
        }

        player.updateBomberAnimation(dt, moving, direction);

    }
}
