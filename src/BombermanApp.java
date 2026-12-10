import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import core.GameManager;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import utils.SoundManager;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.control.ScrollPane;

public class BombermanApp extends Application {

    private Stage stage;
    private AnimationTimer menuEffects;
    private MediaPlayer menuMusic;

    // hieu ung sanh cho
    private void startMenuEffects(StackPane root) {

        if (menuEffects != null) {
            menuEffects.stop();
        }

        Canvas canvas = new Canvas();
        canvas.widthProperty().bind(root.widthProperty());
        canvas.heightProperty().bind(root.heightProperty());

        GraphicsContext gc = canvas.getGraphicsContext2D();

        class Ember {
            double x, y, size, speed, drift;

            void reset(double width, double height) {
                x = Math.random() * width;
                y = height + Math.random() * 100;
                size = 1.5 + Math.random() * 3;
                speed = 20 + Math.random() * 45;
                drift = -10 + Math.random() * 20;
            }
        }

        Ember[] embers = new Ember[55];

        for (int i = 0; i < embers.length; i++) {
            embers[i] = new Ember();
            embers[i].reset(1200, 800);
            embers[i].y = Math.random() * 800;
        }

        final long[] lastTime = {0};

        menuEffects = new AnimationTimer() {
            @Override
            public void handle(long now) {

                double width = canvas.getWidth();
                double height = canvas.getHeight();

                if (width <= 0 || height <= 0) return;

                double dt = lastTime[0] == 0
                        ? 0.016
                        : Math.min((now - lastTime[0]) / 1_000_000_000.0, 0.05);

                lastTime[0] = now;

                double time = now / 1_000_000_000.0;

                gc.clearRect(0, 0, width, height);

                for (Ember ember : embers) {

                    ember.y -= ember.speed * dt;
                    ember.x += ember.drift * dt;

                    if (ember.y < -10 || ember.x < -10 || ember.x > width + 10) {
                        ember.reset(width, height);
                    }

                    double alpha = 0.35 + 0.55 *
                            Math.abs(Math.sin(time * 3 + ember.x));

                    // Ánh sáng tàn lửa
                    gc.setGlobalAlpha(alpha * 0.25);
                    gc.setFill(Color.rgb(255, 120, 20));

                    gc.fillOval(
                            ember.x - 3,
                            ember.y - 3,
                            ember.size + 6,
                            ember.size + 6
                    );

                    // Hạt lửa chính
                    gc.setGlobalAlpha(alpha);
                    gc.setFill(Color.rgb(255, 175, 65));

                    gc.fillOval(
                            ember.x,
                            ember.y,
                            ember.size,
                            ember.size
                    );
                }

                gc.setGlobalAlpha(1);
            }
        };

        root.getChildren().add(canvas);
        menuEffects.start();
    }

    // phát nhạc
    private void playMenuMusic() {
        if (!SoundManager.isMusicEnabled()) {
            return;
        }

        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }

        var musicUrl = getClass().getResource("/sounds/background.mp3");

        if (musicUrl == null) {
            System.out.println("Cannot find menu music!");
            return;
        }

        Media media = new Media(musicUrl.toExternalForm());
        menuMusic = new MediaPlayer(media);
        menuMusic.setCycleCount(MediaPlayer.INDEFINITE);
        menuMusic.setVolume(0.35);
        menuMusic.play();
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        showMenu();

        stage.setTitle("Bomberman");
        stage.setMinWidth(760);
        stage.setMinHeight(580);
        stage.show();
    }

    private void showMenu() {

        SoundManager.stopBackgroundMusic();

        playMenuMusic();

        StackPane root = new StackPane();

        // Background
        var imageUrl = getClass().getResource("/images/menu_bg_clean.png");

        if (imageUrl != null) {
            ImageView bg = new ImageView(
                    new Image(imageUrl.toExternalForm())
            );

            bg.setPreserveRatio(false);
            bg.fitWidthProperty().bind(root.widthProperty());
            bg.fitHeightProperty().bind(root.heightProperty());

            root.getChildren().add(bg);
        } else {
            root.setStyle("-fx-background-color: #111827;");
        }

        // Dark overlay nhẹ
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(Color.rgb(0, 0, 0, 0.12));

        root.getChildren().add(overlay);
        startMenuEffects(root);

        // Menu buttons
        Button play = createButton("▶  PLAY GAME", "#087C35", "#39F779");
        Button guide = createButton("HOW TO PLAY", "#263D55", "#8BB8D9");
        Button settings = createButton("⚙  SETTINGS", "#263D55", "#8BB8D9");
        Button exit = createButton("✕  EXIT", "#A31320", "#FF4545");
        play.setOnAction(e -> startGame());
        guide.setOnAction(e -> showGuide());
        settings.setOnAction(e -> showSettings());
        exit.setOnAction(e -> Platform.exit());

        VBox menu = new VBox(18, play, guide, settings, exit);
        menu.setAlignment(Pos.CENTER);
        menu.setPadding(new Insets(20));
        menu.setMaxWidth(340);

        StackPane.setAlignment(menu, Pos.CENTER_RIGHT);
        StackPane.setMargin(menu, new Insets(60, 195, 0, 0));
        root.getChildren().add(menu);

        stage.setScene(new Scene(root, 1200, 800));
    }

    private Button createButton(String text, String baseColor, String glowColor) {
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


    private void showGuide() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("How to Play");
        alert.setHeaderText(null);

        // MAIN TITLE
        Label title = new Label("HOW TO PLAY");
        title.setStyle(
                "-fx-font-size:32px;" +
                        "-fx-font-family:'Arial Black';" +
                        "-fx-text-fill:#facc15;"
        );

        // CONTROLS
        Label controlsTitle = new Label("CONTROLS");
        controlsTitle.setStyle(
                "-fx-font-size:20px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:#facc15;"
        );

        Label controls = new Label(
                "W / A / S / D       Move character\n" +
                        "ARROW KEYS          Move character\n" +
                        "SPACE               Place bomb\n" +
                        "P                   Pause / Resume\n" +
                        "R                   Restart game"
        );

        controls.setStyle(
                "-fx-font-size:15px;" +
                        "-fx-text-fill:white;" +
                        "-fx-line-spacing:7px;"
        );

        // GAMEPLAY
        Label gameplayTitle = new Label("GAMEPLAY");
        gameplayTitle.setStyle(
                "-fx-font-size:20px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:#facc15;"
        );

        Label gameplay = new Label(
                "• Destroy bricks to explore the map.\n" +
                        "• Avoid explosions and enemy attacks.\n" +
                        "• Use chain reactions to trigger other bombs.\n" +
                        "• Collect power-ups to improve your abilities.\n" +
                        "• Defeat enemies and reach the portal to progress."
        );

        gameplay.setStyle(
                "-fx-font-size:15px;" +
                        "-fx-text-fill:white;" +
                        "-fx-line-spacing:7px;"
        );
        gameplay.setWrapText(true);

        // ENEMY DATABASE
        Label enemyTitle = new Label("ENEMY DATABASE");
        enemyTitle.setStyle(
                "-fx-font-size:22px;" +
                        "-fx-font-family:'Arial Black';" +
                        "-fx-text-fill:#facc15;"
        );

        Label enemies = new Label(
                "NORMAL ENEMY\n" +
                        "A standard enemy that moves around the battlefield.\n\n" +

                        "CHASING ENEMY\n" +
                        "An enemy that actively pursues the player.\n\n" +

                        "FLAME CASTER\n" +
                        "An enemy that uses flame-based attacks.\n\n" +

                        "FINAL BOSS\n" +
                        "The powerful boss waiting at the final stage."
        );

        enemies.setStyle(
                "-fx-font-size:15px;" +
                        "-fx-text-fill:white;" +
                        "-fx-line-spacing:6px;"
        );
        enemies.setWrapText(true);

        // CONTENT
        VBox content = new VBox(
                18,
                title,
                controlsTitle,
                controls,
                gameplayTitle,
                gameplay,
                enemyTitle,
                enemies
        );

        content.setAlignment(Pos.CENTER_LEFT);
        content.setStyle(
                "-fx-background-color:#172536;" +
                        "-fx-padding:25px;"
        );

        // SCROLL PANE
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefViewportHeight(510);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scrollPane.setStyle(
                "-fx-background:#172536;" +
                        "-fx-background-color:#172536;" +
                        "-fx-border-color:transparent;"
        );

        alert.getDialogPane().setContent(scrollPane);
        alert.getDialogPane().setPrefWidth(650);
        alert.getDialogPane().setPrefHeight(620);

        alert.getDialogPane().setStyle(
                "-fx-background-color:#172536;"
        );

        // GOT IT BUTTON
        Button okButton = (Button) alert.getDialogPane()
                .lookupButton(alert.getButtonTypes().get(0));

        okButton.setText("GOT IT");
        okButton.setStyle(
                "-fx-background-color:#087C35;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-weight:bold;" +
                        "-fx-padding:8px 25px;"
        );

        alert.showAndWait();
    }


    private void showSettings() {

        StackPane root = new StackPane();

        // Background
        var imageUrl = getClass().getResource("/images/menu_bg_clean.png");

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

        Button musicButton = createButton(
                getMusicText(),
                "#263D55",
                "#8BB8D9"
        );

        Button soundButton = createButton(
                getSoundText(),
                "#263D55",
                "#8BB8D9"
        );

        Button backButton = createButton(
                "← BACK TO MENU",
                "#087C35",
                "#39F779"
        );

        musicButton.setOnAction(e -> {
            boolean enabled = !SoundManager.isMusicEnabled();

            SoundManager.setMusicEnabled(enabled);

            // Điều khiển cả nhạc nền menu
            if (enabled) {
                playMenuMusic();
            } else if (menuMusic != null) {
                menuMusic.stop();
            }

            musicButton.setText(getMusicText());
        });

        soundButton.setOnAction(e -> {
            SoundManager.setSoundEnabled(
                    !SoundManager.isSoundEnabled()
            );

            soundButton.setText(getSoundText());
        });

        backButton.setOnAction(e -> showMenu());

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

    private String getMusicText() {
        return "MUSIC: "
                + (SoundManager.isMusicEnabled() ? "ON" : "OFF");
    }

    private String getSoundText() {
        return "SOUND EFFECTS: "
                + (SoundManager.isSoundEnabled() ? "ON" : "OFF");
    }


    private void startGame() {

        // dung hieu ung sanh cho
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }

        // Dừng nhạc sảnh chờ
        if (menuMusic != null) {
            menuMusic.stop();
        }

        GameManager manager = new GameManager();

        GameController controller = new GameController(
                manager,
                this::showMenu
        );

        stage.setScene(new Scene(controller.getRoot()));
        controller.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
