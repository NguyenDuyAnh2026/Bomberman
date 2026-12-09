import core.GameManager;
import core.GameState;
import entities.FlameCaster;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import world.GameMap;
import entities.Bomb;
import entities.Enemy;
import world.Portal;
import world.Brick;
import entities.FireBreath;
import entities.FinalBoss;
import entities.LightningStrike;
public class GameView extends Canvas {

    private final GameManager game;
    private final GraphicsContext g;

    // ================= ICON HUD =================

    private final Image heartIcon =
            loadIcon("/images/heart_icon.png");

    private final Image bombIcon =
            loadIcon("/images/bom_icon2.png");

    private final Image flameIcon =
            loadIcon("/images/flame_icon2.png");

    private final Image enemyIcon =
            loadIcon("/images/quai.png");

    // Load ảnh an toàn
    private Image loadIcon(String path) {
        var stream = getClass().getResourceAsStream(path);

        if (stream == null) {
            System.out.println("HUD icon not found: " + path);
            return null;
        }

        return new Image(stream);
    }

    public GameView(GameManager game) {
        super(
                game.getMap().pixelWidth(),
                game.getMap().pixelHeight() + 42
        );

        this.game = game;
        g = getGraphicsContext2D();

        render();
    }

    public void render() {

        GameMap map = game.getMap();
        int t = map.tileSize();
        setWidth(map.pixelWidth());
        setHeight(map.pixelHeight() + 42);

        // ================= BACKGROUND =================

        g.setFill(Color.web("#101827"));
        g.fillRect(0, 0, getWidth(), getHeight());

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

        for (GameManager.Pickup p : game.getPickups()) {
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

        for (GameManager.Flame f : game.getFlames()) {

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

        var p = game.getPlayer();

        double px = p.x * t;
        double py = p.y * t;

        g.drawImage(
                p.getCurrentImage(),
                px,
                py,
                t,
                t
        );

        // ================= HUD =================

        double hudY = map.pixelHeight();

        g.setFill(Color.web("#0F172A"));
        g.fillRect(0, hudY, getWidth(), 42);

        g.setFont(Font.font("Arial", 17));
        g.setFill(Color.WHITE);

        // ---------- LIVES ----------

        if (heartIcon != null) {
            g.drawImage(
                    heartIcon,
                    12, hudY + 8,
                    25, 25
            );
        } else {
            g.fillText("♥", 12, hudY + 27);
        }

        g.fillText(
                "× " + game.getPlayer().lives,
                42, hudY + 27
        );

        // ---------- BOMBS ----------

        if (bombIcon != null) {
            g.drawImage(
                    bombIcon,
                    105, hudY + 8,
                    25, 25
            );
        } else {
            g.fillText("B", 105, hudY + 27);
        }

        g.fillText(
                "× " + game.getPlayer().maxBombs,
                135, hudY + 27
        );

        // ---------- FLAME RANGE ----------

        if (flameIcon != null) {
            g.drawImage(
                    flameIcon,
                    205, hudY + 8,
                    25, 25
            );
        } else {
            g.fillText("F", 205, hudY + 27);
        }

        g.fillText(
                "× " + game.getPlayer().flameRange,
                235, hudY + 27
        );

        // ---------- ENEMIES ----------

        if (enemyIcon != null) {
            g.drawImage(
                    enemyIcon,
                    305, hudY + 8,
                    25, 25
            );
        } else {
            g.fillText("E", 305, hudY + 27);
        }

        g.fillText(
                "× " + game.getEnemies().size(),
                335, hudY + 27
        );

        // ---------- SCORE ----------

        g.setFill(Color.GOLD);
        g.setFont(Font.font("Arial", 17));

        g.fillText(
                "SCORE: " + game.getScore(),
                420, hudY + 27
        );

        // ---------- CONTROLS ----------

        g.setFill(Color.web("#CBD5E1"));
        g.setFont(Font.font("Arial", 14));

        g.fillText(
                "[P] Pause   [R] Restart",
                560, hudY + 27
        );

        // ================= PAUSE SCREEN =================

        if (game.getState() == GameState.PAUSED) {

            g.setFill(Color.rgb(0, 0, 0, 0.6));
            g.fillRect(
                    0, 0,
                    getWidth(), getHeight()
            );

            g.setFill(Color.WHITE);
            g.setFont(Font.font(44));

            g.fillText(
                    "PAUSED",
                    map.pixelWidth() / 2 - 90,
                    map.pixelHeight() / 2
            );
        }
    }
}
