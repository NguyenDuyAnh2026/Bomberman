import core.GameManager;
import entities.Flame;
import items.Pickup;
import entities.FlameCaster;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import world.GameMap;
import entities.Bomb;
import entities.Enemy;
import world.Portal;
import world.Brick;
import entities.FireBreath;
import entities.FinalBoss;
import entities.LightningStrike;
public class GameRenderer {

    private final GameManager game;
    private final GraphicsContext g;
    private final Canvas canvas;

    // ================= ICON HUD =================

    public GameRenderer(GameManager game, Canvas canvas) {
        this.game = game;
        this.canvas = canvas;
        g = canvas.getGraphicsContext2D();
    }

    public void render() {

        GameMap map = game.getMap();
        int t = map.tileSize();
        canvas.setWidth(map.pixelWidth());
        canvas.setHeight(map.pixelHeight() + 42);

        // ================= BACKGROUND =================

        g.setFill(Color.web("#101827"));
        g.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());

        // ================= VẼ MAP =================

        for (int r = 0; r < map.rows(); r++) {
            for (int c = 0; c < map.cols(); c++) {

                double x = c * t;
                double y = r * t;

                char tile = map.get(c, r);

                if (tile == '.') {
                    g.drawImage(
                            map.getGroundImage(c, r),
                            x, y, t, t
                    );
                }

                if (tile == '#') {
                    g.drawImage(
                            map.getWallImage(c, r),
                            x, y, t, t
                    );
                }

                if (tile == 'B') {
                    g.drawImage(
                            Brick.IMAGE,
                            x, y, t, t
                    );
                }

                if (tile == 'O') {
                    if (game.getEnemies().isEmpty()) {
                        g.drawImage(
                                Portal.OPEN_IMAGE,
                                x, y, t, t
                        );
                    } else {
                        g.drawImage(
                                Portal.CLOSED_IMAGE,
                                x, y, t, t
                        );
                    }
                }
            }
        }

        // ================= VẼ PICKUP =================

        for (Pickup p : game.getPickups()) {
            g.drawImage(
                    p.getImage(),
                    p.col * t,
                    p.row * t,
                    t,
                    t
            );
        }

        // ================= VẼ BOM =================

        for (Bomb b : game.getBombs()) {

            double scale = b.getPulseScale();

            double size = t * scale;

            double x = b.col * t + (t - size) / 2;
            double y = b.row * t + (t - size) / 2;

            g.drawImage(
                    b.getCurrentFrame(),
                    x,
                    y,
                    size,
                    size
            );
        }
        // ================= VẼ FLAMES =================

        for (Flame f : game.getFlames()) {

            if (!f.isActive()) {
                continue;
            }

            g.drawImage(
                    f.getCurrentFrame(),
                    f.col * t,
                    f.row * t,
                    t,
                    t
            );
        }
        // ================= VẼ FIRE BREATH =================

        for (FireBreath fire : game.getFireBreaths()) {

            if (!fire.isActive()) {
                continue;
            }

            fire.draw(g, t);
        }
        // ================= VẼ SÉT =================

        for (LightningStrike strike : game.getLightningStrikes()) {

            g.drawImage(
                    strike.getCurrentImage(),
                    strike.getCol() * t,
                    strike.getRow() * t,
                    t,
                    t
            );
        }
        // ================= VẼ ENEMY =================

        for (Enemy e : game.getEnemies()) {

            double x = e.x * t;
            double y = e.y * t;

            g.drawImage(
                    e.getCurrentImage(),
                    x, y, t, t
            );

            if (e instanceof FlameCaster) {

                FlameCaster boss = (FlameCaster) e;

                int hp = boss.getLives();

                // Nền thanh máu
                g.setFill(Color.DARKGRAY);
                g.fillRect(x + 5, y - 8, 40, 5);

                // Phần máu còn lại
                g.setFill(Color.RED);
                g.fillRect(x + 5, y - 8, 40.0 * hp / 3, 5);
            }
        }
        // ================= VẼ FINAL BOSS =================

        FinalBoss boss = game.getFinalBoss();

        if (boss != null && !boss.isDefeated()) {

            double x = boss.getCol() * t;
            double y = boss.getRow() * t;

            // Boss chiếm 3x3 ô
            g.drawImage(
                    boss.getCurrentImage(),
                    x,
                    y,
                    t * 3,
                    t * 3
            );

            // Thanh máu
            double barWidth = t * 3;
            double barX = x;
            double barY = y - 13;

            g.setFill(Color.DARKGRAY);
            g.fillRoundRect(
                    barX,
                    barY,
                    barWidth,
                    8,
                    5,
                    5
            );

            g.setFill(Color.RED);
            g.fillRoundRect(
                    barX,
                    barY,
                    barWidth * boss.getHp() / boss.getMaxHp(),
                    8,
                    5,
                    5
            );

            // Tên phase
            g.setFill(Color.WHITE);
            g.setFont(Font.font("Arial", 13));

            String phaseName;

            switch (boss.getPhase()) {
                case WATER:
                    phaseName = "WATER DRAGON";
                    break;

                case FIRE:
                    phaseName = "FIRE DRAGON";
                    break;

                default:
                    phaseName = "LIGHTNING DRAGON";
                    break;
            }

            g.fillText(phaseName, x, barY - 4);
        }

        // ================= VẼ PLAYER =================

        entities.Bomber p = game.getPlayer();

        double px = p.x * t;
        double py = p.y * t;

        g.drawImage(
                p.getCurrentImage(),
                px,
                py,
                t,
                t
        );

        HudRenderer.draw(g, game, map, canvas.getWidth(), canvas.getHeight());
    }
}
