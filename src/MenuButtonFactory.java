import javafx.animation.ScaleTransition;
import javafx.scene.control.Button;
import javafx.util.Duration;

public final class MenuButtonFactory {
    private MenuButtonFactory() { }

    public static Button create(String text, String baseColor, String glowColor) {
        Button button = new Button(text);

        button.setPrefSize(330, 68);
        button.setMaxWidth(330);

        String normalStyle =
                "-fx-background-color: linear-gradient(to bottom, " +
                        glowColor + " 0%, " + baseColor + " 55%, #101820 100%);" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: " + glowColor + ";" +
                        "-fx-border-width: 2.5;" +
                        "-fx-border-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.9), 16, 0.5, 0, 8);" +
                        "-fx-cursor: hand;";

        String hoverStyle =
                "-fx-background-color: linear-gradient(to bottom, white, " +
                        glowColor + ", " + baseColor + ");" +
                        "-fx-text-fill: white;" +
                        "-fx-font-family: 'Arial Black';" +
                        "-fx-font-size: 20px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: white;" +
                        "-fx-border-width: 3;" +
                        "-fx-border-radius: 12;" +
                        "-fx-effect: dropshadow(gaussian, " + glowColor + ", 28, 0.8, 0, 0);" +
                        "-fx-cursor: hand;";

        button.setStyle(normalStyle);

        button.setOnMouseEntered(e -> {
            button.setStyle(hoverStyle);

            ScaleTransition scale = new ScaleTransition(
                    Duration.millis(150), button
            );
            scale.setToX(1.07);
            scale.setToY(1.07);
            scale.play();
        });

        button.setOnMouseExited(e -> {
            button.setStyle(normalStyle);

            ScaleTransition scale = new ScaleTransition(
                    Duration.millis(150), button
            );
            scale.setToX(1);
            scale.setToY(1);
            scale.play();
        });

        button.setOnMousePressed(e -> {
            button.setTranslateY(4);
            button.setScaleX(0.97);
            button.setScaleY(0.97);
        });

        button.setOnMouseReleased(e -> {
            button.setTranslateY(0);
            button.setScaleX(button.isHover() ? 1.07 : 1);
            button.setScaleY(button.isHover() ? 1.07 : 1);
        });

        return button;
    }
}
