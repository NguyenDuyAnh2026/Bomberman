package core;

import java.util.List;
import java.util.function.IntConsumer;
import entities.Bomber;
import entities.Enemy;
import entities.Flame;
import entities.FlameCaster;
import entities.FireBreath;
import entities.FinalBoss;
import entities.LightningStrike;

/** Resolves damage from bombs, boss lightning, fire attacks, and enemy contact. */
final class GameCombatSystem {
    private GameCombatSystem() { }

    static final class Result {
        final double fireDamageCooldown;
        final boolean gameOver;

        Result(double cooldown, boolean gameOver) {
            this.fireDamageCooldown = cooldown;
            this.gameOver = gameOver;
        }
    }

    static Result resolve(Bomber player, FinalBoss boss, List<Enemy> enemies,
            List<Flame> flames, List<LightningStrike> strikes,
            List<FireBreath> fireBreaths, double damageCooldown,
            Runnable loseLife, Runnable resetPlayer, IntConsumer addScore) {
        double fireCooldown = damageCooldown;

        for (Flame flame : flames) {
            if (!flame.isActive()) continue;
            if (player.col == flame.col && player.row == flame.row) {
                loseLife.run();
                if (player.lives <= 0) return new Result(fireCooldown, true);
            }
            if (boss != null && !boss.isDefeated()
                    && flame.col >= boss.getCol() && flame.col < boss.getCol() + 3
                    && flame.row >= boss.getRow() && flame.row < boss.getRow() + 3) {
                boss.takeDamage();
            }
            for (Enemy enemy : enemies) {
                if (enemy.dying || enemy.col != flame.col || enemy.row != flame.row) continue;
                if (enemy instanceof FlameCaster) {
                    ((FlameCaster) enemy).takeDamage();
                    if (enemy.dying) addScore.accept(enemy.getScoreValue());
                } else {
                    enemy.startDying();
                    addScore.accept(enemy.getScoreValue());
                }
            }
        }

        for (LightningStrike strike : strikes) {
            if (strike.shouldDamagePlayer() && player.col == strike.getCol()
                    && player.row == strike.getRow() && fireCooldown <= 0) {
                player.lives--;
                fireCooldown = 1.0;
                resetPlayer.run();
                if (player.lives <= 0) return new Result(fireCooldown, true);
            }
        }

        if (fireCooldown <= 0) {
            boolean playerHit = false;
            int playerCol = (int) Math.round(player.x);
            int playerRow = (int) Math.round(player.y);
            for (FireBreath fire : fireBreaths) {
                if (!fire.isActive()) continue;
                for (FireBreath.Segment segment : fire.getSegments()) {
                    if (segment.col == playerCol && segment.row == playerRow) {
                        playerHit = true;
                        break;
                    }
                }
                if (playerHit) break;
            }
            if (playerHit) {
                fireCooldown = 1.0;
                loseLife.run();
                if (player.lives <= 0) return new Result(fireCooldown, true);
            }
        }

        for (Enemy enemy : enemies) {
            if (!enemy.dying && enemy.col == player.col && enemy.row == player.row) {
                loseLife.run();
                if (player.lives <= 0) return new Result(fireCooldown, true);
                break;
            }
        }
        return new Result(fireCooldown, false);
    }
}
