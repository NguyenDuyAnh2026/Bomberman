import core.GameManager;
import core.GameState;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.image.Image;
import java.io.InputStream;

final class HudRenderer {
    private HudRenderer() { }
    private static Image loadIcon(String path) {
        InputStream stream = HudRenderer.class.getResourceAsStream(path);
        if (stream == null) { System.out.println("HUD icon not found: " + path); return null; }
        return new Image(stream);
    }
    private static final Image HEART_ICON = loadIcon("/images/heart_icon.png");
    private static final Image BOMB_ICON = loadIcon("/images/bom_icon2.png");
    private static final Image FLAME_ICON = loadIcon("/images/flame_icon2.png");
    private static final Image ENEMY_ICON = loadIcon("/images/quai.png");

    static void draw(GraphicsContext g, GameManager game, world.GameMap map, double width, double height) {
        Image heartIcon = HEART_ICON;
        Image bombIcon = BOMB_ICON;
        Image flameIcon = FLAME_ICON;
        Image enemyIcon = ENEMY_ICON;
        // ================= HUD =================

        double hudY = map.pixelHeight();

        g.setFill(Color.web("#0F172A"));
        g.fillRect(0, hudY, width, 42);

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
                    width, height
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
