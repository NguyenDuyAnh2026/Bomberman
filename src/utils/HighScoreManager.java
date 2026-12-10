
package utils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class HighScoreManager {

    private static final Path FILE_PATH =
            Path.of("data", "highscore.txt");

    public static int getHighScore() {
        try {
            if (!Files.exists(FILE_PATH)) {
                return 0;
            }

            String content = Files.readString(
                    FILE_PATH,
                    StandardCharsets.UTF_8
            ).trim();

            return Math.max(0, Integer.parseInt(content));

        } catch (IOException | NumberFormatException e) {
            return 0;
        }
    }

    public static int updateHighScore(int currentScore) {
        int highScore = getHighScore();

        if (currentScore > highScore) {
            try {
                Files.createDirectories(FILE_PATH.getParent());

                Files.writeString(
                        FILE_PATH,
                        String.valueOf(currentScore),
                        StandardCharsets.UTF_8
                );

                return currentScore;

            } catch (IOException e) {
                System.err.println("Không thể lưu High Score: "
                        + e.getMessage());
            }
        }

        return highScore;
    }
}
