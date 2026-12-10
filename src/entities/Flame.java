package entities;

import javafx.scene.image.Image;

public class Flame {

    // ===== FLAME TYPE =====

    public enum Type {
        CENTER, BODY
    }

    // ===== FLAME DIRECTION =====
    public enum Direction {
        NONE, LEFT, RIGHT, UP, DOWN
    }

    // ===== EXPLOSION ANIMATION FRAMES =====
    public static final Image[] CENTER_FRAMES =
            loadFrames("/images/explosion/center/");

    public static final Image[] HORIZONTAL_FRAMES =
            loadFrames("/images/explosion/horizontal/");

    public static final Image[] VERTICAL_FRAMES =
            loadFrames("/images/explosion/vertical/");

    // ===== LOAD 4 FRAMES =====
    private static Image[] loadFrames(String folder) {

        Image[] frames = new Image[4];

        for (int i = 0; i < 4; i++) {

            String path = folder + "frame" + (i + 1) + ".png";

            frames[i] = new Image(
                    Flame.class.getResourceAsStream(path)
            );
        }

        return frames;
    }

    // ===== FLAME POSITION & STATE =====
    public final int col, row;

    public final Type type;
    public final Direction direction;

    public double delay;
    public double timer = 0.45;
    public double animationTimer = 0;

    // ===== CONSTRUCTOR =====
    public Flame(int col, int row, double delay,
                 Type type, Direction direction) {

        this.col = col;
        this.row = row;
        this.delay = delay;
        this.type = type;
        this.direction = direction;
    }

    // ===== CHECK FLAME ACTIVE =====
    public boolean isActive() {
        return delay <= 0;
    }

    // ===== GET CURRENT ANIMATION FRAME =====
    public Image getCurrentFrame() {

        int frameIndex = (int) (animationTimer / 0.08) % 4;

        switch (type) {

            case CENTER:
                return CENTER_FRAMES[frameIndex];

            case BODY:
                if (direction == Direction.LEFT
                        || direction == Direction.RIGHT) {

                    return HORIZONTAL_FRAMES[frameIndex];
                }

                return VERTICAL_FRAMES[frameIndex];

            default:
                return CENTER_FRAMES[0];
        }
    }
}
