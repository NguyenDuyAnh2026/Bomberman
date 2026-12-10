import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import utils.SoundManager;

public final class SettingsScreen {
    private SettingsScreen() { }

    private static String getMusicText() {
        return "MUSIC: "
                + (SoundManager.isMusicEnabled() ? "ON" : "OFF");
    }
    private static String getSoundText() {
        return "SOUND EFFECTS: "
                + (SoundManager.isSoundEnabled() ? "ON" : "OFF");
    }
    public static void show(Stage stage, Runnable playMenuMusic, Runnable stopMenuMusic, Runnable backToMenu) {

        StackPane root = new StackPane();

        // Background
        java.net.URL imageUrl = SettingsScreen.class.getResource("/images/menu_bg_clean.png");

        if (imageUrl != null) {
            ImageView bg = new ImageView(
                    new Image(imageUrl.toExternalForm())
            );

            bg.setPreserveRatio(false);
            bg.fitWidthProperty().bind(root.widthProperty());
            bg.fitHeightProperty().bind(root.heightProperty());

            root.getChildren().add(bg);
        }

        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(Color.rgb(0, 0, 0, 0.65));

        root.getChildren().add(overlay);

        Label title = new Label("GAME SETTINGS");
        title.setStyle(
                "-fx-font-size:38px;" +
                        "-fx-font-family:'Arial Black';" +
                        "-fx-text-fill:#facc15;"
        );

        Button musicButton = MenuButtonFactory.create(
                getMusicText(),
                "#263D55",
                "#8BB8D9"
        );

        Button soundButton = MenuButtonFactory.create(
                getSoundText(),
                "#263D55",
                "#8BB8D9"
        );

        Button backButton = MenuButtonFactory.create(
                "← BACK TO MENU",
                "#087C35",
                "#39F779"
        );

        musicButton.setOnAction(e -> {
            boolean enabled = !SoundManager.isMusicEnabled();

            SoundManager.setMusicEnabled(enabled);

            // Điều khiển cả nhạc nền menu
            if (enabled) {
                playMenuMusic.run();
            } else {
                stopMenuMusic.run();
            }

            musicButton.setText(getMusicText());
        });

        soundButton.setOnAction(e -> {
            SoundManager.setSoundEnabled(
                    !SoundManager.isSoundEnabled()
            );

            soundButton.setText(getSoundText());
        });

        backButton.setOnAction(e -> backToMenu.run());

        VBox settingsBox = new VBox(
                22,
                title,
                musicButton,
                soundButton,
                backButton
        );

        settingsBox.setAlignment(Pos.CENTER);

        root.getChildren().add(settingsBox);

        stage.setScene(new Scene(root, 1200, 800));
    }
}
