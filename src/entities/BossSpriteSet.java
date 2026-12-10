package entities;

import java.io.InputStream;
import javafx.scene.image.Image;

/** Loads and groups the sprite frames belonging to a boss phase. */
final class BossSpriteSet {
    final Image[] idleFrames;
    final Image[] summonFrames;
    final Image[] tiredFrames;
    final Image[] lightningFrames;

    private BossSpriteSet(Image[] idle, Image[] summon, Image[] tired, Image[] lightning) {
        idleFrames = idle;
        summonFrames = summon;
        tiredFrames = tired;
        lightningFrames = lightning;
    }

    static BossSpriteSet load(FinalBoss.Phase phase) {
        String folder = switch (phase) {
            case WATER -> "/images/final_boss/water";
            case FIRE -> "/images/final_boss/fire";
            case LIGHTNING -> "/images/final_boss/lightning";
        };
        Image[] idle = frames(folder, "idle", 2);
        Image[] summon = frames(folder, "summon", 2);
        Image[] tired = phase == FinalBoss.Phase.WATER ? null : frames(folder, "tired", 2);
        Image[] lightning = phase == FinalBoss.Phase.LIGHTNING ? frames(folder, "cast_lightning", 2) : null;
        return new BossSpriteSet(idle, summon, tired, lightning);
    }

    private static Image[] frames(String folder, String prefix, int count) {
        Image[] result = new Image[count];
        for (int i = 0; i < count; i++) {
            String path = folder + "/" + prefix + "_" + (i + 1) + ".png";
            InputStream stream = BossSpriteSet.class.getResourceAsStream(path);
            if (stream == null) throw new IllegalStateException("Không tìm thấy ảnh: " + path);
            result[i] = new Image(stream);
        }
        return result;
    }
}
