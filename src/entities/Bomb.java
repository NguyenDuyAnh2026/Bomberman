
package entities;

import javafx.scene.image.Image;

public class Bomb extends GameObject {

    public double timer = 1.7;
    public final int range;

    // 4 frame animation của quả bom
    public static final Image[] FRAMES = {
            new Image(Bomb.class.getResource("/images/bomb/boom1.png").toExternalForm()),
            new Image(Bomb.class.getResource("/images/bomb/boom2.png").toExternalForm()),
            new Image(Bomb.class.getResource("/images/bomb/boom3.png").toExternalForm()),
            new Image(Bomb.class.getResource("/images/bomb/boom4.png").toExternalForm())
    };

    // Bộ đếm thời gian animation
    public double animationTimer = 0;

    public Bomb(int col, int row, int range) {
        super(col, row);
        this.range = range;
    }

    // Lấy frame hiện tại
    public Image getCurrentFrame() {
        int frameIndex = (int) (animationTimer / 0.12) % 4;
        return FRAMES[frameIndex];
    }

    public double getPulseScale() {
        return 1.0 + 0.08 * Math.sin(animationTimer * 8);
    }
}
