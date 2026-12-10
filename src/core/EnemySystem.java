package core;

import entities.*;
import world.GameMap;
import pathfinding.PathFinder;
import java.util.*;

/** Cập nhật hành vi, di chuyển và animation của Boss, quái và đòn đánh phụ. */
public final class EnemySystem {
    private EnemySystem() { }

    public static void update(double dt, GameMap map, Bomber player,
            List<Enemy> enemies, FinalBoss finalBoss, List<Bomb> bombs,
            List<FireBreath> fireBreaths, List<LightningStrike> lightningStrikes,
            Random random) {
        // ===== CẬP NHẬT FINAL BOSS =====

        if (finalBoss != null && !finalBoss.isDefeated()) {

            finalBoss.update(
                    dt,
                    map,
                    enemies,
                    (int) Math.round(player.x),
                    (int) Math.round(player.y),
                    lightningStrikes
            );
        }

    // ===== CẬP NHẬT SÉT =====

        Iterator<LightningStrike> lightningIterator =
                lightningStrikes.iterator();

        while (lightningIterator.hasNext()) {

            LightningStrike strike = lightningIterator.next();

            strike.update(dt);

            if (strike.isFinished()) {
                lightningIterator.remove();
            }
        }

        // ===== QUÁI DI CHUYỂN VÀ AI =====

        Iterator<Enemy> enemyIterator = enemies.iterator();

        while (enemyIterator.hasNext()) {

            Enemy e = enemyIterator.next();

            // Quái đang chết
            if (e.dying) {

                e.updateEnemyAnimation(
                        dt,
                        false,
                        Enemy.Direction.DOWN
                );

                if (e.isDeathAnimationFinished()) {
                    enemyIterator.remove();
                }

                continue;
            }

            e.timer -= dt;

            // ===== DI CHUYỂN MƯỢT =====

            // ===== DI CHUYỂN MƯỢT =====

// Nếu ô đích nằm trong vùng Boss thì hủy di chuyển
            if (e.moving && CollisionChecker.bossAt(finalBoss, e.targetCol, e.targetRow)) {
                e.moving = false;
                e.targetCol = e.col;
                e.targetRow = e.row;

                e.x = e.col;
                e.y = e.row;
            }

            if (e.moving) {

                double dx = e.targetCol - e.x;
                double dy = e.targetRow - e.y;

                double distance = Math.sqrt(dx * dx + dy * dy);
                double step = e.moveSpeed * dt;

                if (distance <= step) {

                    e.x = e.targetCol;
                    e.y = e.targetRow;

                    e.col = e.targetCol;
                    e.row = e.targetRow;

                    e.moving = false;

                } else {

                    e.x += dx / distance * step;
                    e.y += dy / distance * step;
                }
            }

            // ===== FLAME CASTER =====

            if (e instanceof FlameCaster) {

                FlameCaster caster = (FlameCaster) e;

                int playerCol = (int) Math.round(player.x);
                int playerRow = (int) Math.round(player.y);

                boolean clearLine = CollisionChecker.hasClearLineOfSight(
                        map, caster.col, caster.row, playerCol, playerRow
                );
                caster.updateFlameCaster(
                        dt,
                        playerCol,
                        playerRow,
                        clearLine
                );
                Enemy.Direction casterDirection = caster.getDirection();

                if (caster.moving) {

                    if (caster.targetCol > caster.col) {
                        casterDirection = Enemy.Direction.RIGHT;

                    } else if (caster.targetCol < caster.col) {
                        casterDirection = Enemy.Direction.LEFT;

                    } else if (caster.targetRow > caster.row) {
                        casterDirection = Enemy.Direction.DOWN;

                    } else if (caster.targetRow < caster.row) {
                        casterDirection = Enemy.Direction.UP;
                    }
                }

                caster.setDirection(casterDirection);

                // Kiểm tra ô đích trước khi di chuyển
                if (caster.moving) {

                    int nx = caster.targetCol;
                    int ny = caster.targetRow;

                    if (!map.isWalkable(nx, ny)
                            || CollisionChecker.bombAt(bombs, nx, ny)
                            || CollisionChecker.bossAt(finalBoss, nx, ny)) {

                        caster.moving = false;
                        caster.targetCol = caster.col;
                        caster.targetRow = caster.row;
                    }
                }

                // Tạo luồng lửa khi kết thúc chuẩn bị
                if (caster.getState() == FlameCaster.State.ATTACK) {

                    FireBreath.Direction fireDirection =
                            FireBreath.Direction.valueOf(
                                    caster.getDirection().name()
                            );

                    fireBreaths.add(
                            new FireBreath(
                                    map,
                                    caster.col,
                                    caster.row,
                                    fireDirection,
                                    3
                            )
                    );
                }

                // Không ghi đè animation phun lửa
                if (caster.getState() != FlameCaster.State.PREPARE
                        && caster.getState() != FlameCaster.State.ATTACK) {

                    caster.updateEnemyAnimation(
                            dt,
                            caster.moving,
                            caster.getDirection()
                    );
                }

                continue;
            }

            // ===== CHASING ENEMY =====

            if (!e.moving && e.timer <= 0) {

                if (e instanceof ChasingEnemy) {

                    int playerCol = (int) Math.round(player.x);
                    int playerRow = (int) Math.round(player.y);

                    List<int[]> path = PathFinder.findPath(
                            map,
                            e.col,
                            e.row,
                            playerCol,
                            playerRow
                    );

                    if (!path.isEmpty()) {

                        int[] nextStep = path.get(0);

                        int nx = nextStep[0];
                        int ny = nextStep[1];

                        if (map.isWalkable(nx, ny)
                                && !CollisionChecker.bombAt(bombs, nx, ny)
                                && !CollisionChecker.bossAt(finalBoss, nx, ny)) {

                            e.targetCol = nx;
                            e.targetRow = ny;
                            e.moving = true;
                        }
                    }

                    e.timer = 0.2;

                } else {

                    // ===== ENEMY DI CHUYỂN NGẪU NHIÊN =====

                    int[][] dirs = {
                            {1, 0},
                            {-1, 0},
                            {0, 1},
                            {0, -1}
                    };

                    int[] d = dirs[random.nextInt(4)];

                    int nx = e.col + d[0];
                    int ny = e.row + d[1];
                    if (map.isWalkable(nx, ny)
                            && !CollisionChecker.bombAt(bombs, nx, ny)
                            && !CollisionChecker.bossAt(finalBoss, nx, ny)) {

                        e.targetCol = nx;
                        e.targetRow = ny;
                        e.moving = true;
                    }

                    e.timer = 0.45 + random.nextDouble() * 0.4;
                }
            }

            // ===== ANIMATION QUÁI THƯỜNG =====

            Enemy.Direction enemyDirection = Enemy.Direction.DOWN;

            if (e.moving) {

                if (e.targetCol > e.col) {
                    enemyDirection = Enemy.Direction.RIGHT;

                } else if (e.targetCol < e.col) {
                    enemyDirection = Enemy.Direction.LEFT;

                } else if (e.targetRow > e.row) {
                    enemyDirection = Enemy.Direction.DOWN;

                } else if (e.targetRow < e.row) {
                    enemyDirection = Enemy.Direction.UP;
                }
            }

            e.updateEnemyAnimation(
                    dt,
                    e.moving,
                    enemyDirection
            );
        }

    }
}
