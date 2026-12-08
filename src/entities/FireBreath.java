
package entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import world.GameMap;

import java.util.ArrayList;
import java.util.List;

public class FireBreath {

    // ===== HƯỚNG PHUN LỬA =====

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    // ===== LOẠI ĐOẠN LỬA =====

    public enum Part {
        CENTER, MIDDLE, END
    }

    // ===== ANIMATION =====

    private static final double FRAME_TIME = 0.12;

    private static final double LIFE_TIME = 0.45;

    private static final Image[] CENTER_FRAMES =
            loadFrames("center");

    private static final Image[] MIDDLE_FRAMES =
            loadFrames("middle");

    private static final Image[] END_FRAMES =
            loadFrames("end");

    private static Image[] loadFrames(String name) {

        Image[] frames = new Image[2];

        for (int i = 0; i < 2; i++) {

            String path = "/images/fire_breath/"
                    + name + "_" + (i + 1) + ".png";

            var stream = FireBreath.class
                    .getResourceAsStream(path);

            if (stream == null) {
                throw new IllegalStateException(
                        "Không tìm thấy ảnh: " + path
                );
            }

            frames[i] = new Image(stream);
        }

        return frames;
    }

    // ===== MỘT Ô LỬA =====

    public static class Segment {

        public final int col;
        public final int row;

        public final Part part;

        public Segment(int col, int row, Part part) {
            this.col = col;
            this.row = row;
            this.part = part;
        }
    }

    // ===== THUỘC TÍNH LUỒNG LỬA =====

    private final List<Segment> segments = new ArrayList<>();

    private final Direction direction;

    private double animationTimer = 0;

    private double lifeTimer = LIFE_TIME;

    // ===== CONSTRUCTOR =====

    public FireBreath(
            GameMap map,
            int startCol,
            int startRow,
            Direction direction,
            int maxRange
    ) {

        this.direction = direction;

        int dx = 0;
        int dy = 0;

        switch (direction) {

            case RIGHT:
                dx = 1;
                break;

            case LEFT:
                dx = -1;
                break;

            case DOWN:
                dy = 1;
                break;

            case UP:
                dy = -1;
                break;
        }

        // Tìm các ô có thể phun lửa

        List<int[]> positions = new ArrayList<>();

        for (int i = 1; i <= maxRange; i++) {

            int col = startCol + dx * i;
            int row = startRow + dy * i;

            // Gặp vật cản thì dừng

            if (!map.isWalkable(col, row)) {
                break;
            }

            positions.add(new int[]{col, row});
        }

        // Ghép center, middle, end

        for (int i = 0; i < positions.size(); i++) {

            int col = positions.get(i)[0];
            int row = positions.get(i)[1];

            Part part;

            if (i == 0) {
                part = Part.CENTER;

            } else if (i == positions.size() - 1) {
                part = Part.END;

            } else {
                part = Part.MIDDLE;
            }

            segments.add(new Segment(col, row, part));
        }
    }

    // ===== UPDATE =====

    public void update(double dt) {

        animationTimer += dt;

        lifeTimer -= dt;
    }

    // ===== CHECK ACTIVE =====

    public boolean isActive() {
        return lifeTimer > 0;
    }

    // ===== GET SEGMENTS =====

    public List<Segment> getSegments() {
        return segments;
    }

    // ===== GET CURRENT FRAME =====

    private Image getCurrentFrame(Part part) {

        int frame = animationTimer < FRAME_TIME ? 0 : 1;

        switch (part) {

            case CENTER:
                return CENTER_FRAMES[frame];

            case MIDDLE:
                return MIDDLE_FRAMES[frame];

            case END:
                return END_FRAMES[frame];

            default:
                return null;
        }
    }

    // ===== XOAY ẢNH =====

    private double getRotation() {

        switch (direction) {

            case RIGHT:
                return 0;

            case DOWN:
                return 90;

            case LEFT:
                return 180;

            case UP:
                return 270;

            default:
                return 0;
        }
    }

    // ===== DRAW =====

    public void draw(GraphicsContext g, int tileSize) {

        if (!isActive()) {
            return;
        }

        double rotation = getRotation();

        for (Segment segment : segments) {

            Image image = getCurrentFrame(segment.part);

            double x = segment.col * tileSize;
            double y = segment.row * tileSize;

            g.save();

            g.translate(
                    x + tileSize / 2.0,
                    y + tileSize / 2.0
            );

            g.rotate(rotation);

            g.drawImage(
                    image,
                    -tileSize / 2.0,
                    -tileSize / 2.0,
                    tileSize,
                    tileSize
            );

            g.restore();
        }
    }
}
