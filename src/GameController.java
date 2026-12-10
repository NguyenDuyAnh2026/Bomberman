
import core.GameManager;
import utils.SoundManager;
import core.GameState;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.StackPane;
import javafx.scene.input.KeyCode;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import utils.InputHandler;
import utils.HighScoreManager;

public class GameController {

    private final GameManager manager;
    private final Runnable backToMenu;
    private final GameView view;
    private final StackPane root = new StackPane();
    private final InputHandler input = new InputHandler();

    private AnimationTimer loop;
    private long last = 0;

    private VBox endOverlay;
    private VBox pauseOverlay;
    private Rectangle pauseShade;

    public GameController(GameManager manager, Runnable backToMenu) {
        this.manager = manager;
        this.backToMenu = backToMenu;
        this.view = new GameView(manager);

        root.getChildren().add(view);

        root.setOnKeyPressed(e -> {
            input.keyPressed(e.getCode());

            if (e.getCode() == KeyCode.P) {
                if (manager.getState() == GameState.PLAYING) {
                    manager.togglePause();
                    showPause();
                } else if (manager.getState() == GameState.PAUSED) {
                    manager.togglePause();
                    hidePause();
                }
            }

            if (e.getCode() == KeyCode.R) {
                manager.restart();
                hidePause();
                last = 0;
            }
        });

        root.setOnKeyReleased(e -> input.keyReleased(e.getCode()));
        root.setFocusTraversable(true);
    }

    public StackPane getRoot() {
        return root;
    }

    public void start() {
        SoundManager.startBackgroundMusic();

        loop = new AnimationTimer() {
            public void handle(long now) {
                if (last == 0) last = now;

                double dt = Math.min(.05, (now - last) / 1e9);
                last = now;

                manager.update(dt, input);
                view.render();

                if (manager.getState() == GameState.WON ||
                        manager.getState() == GameState.LOST) {
                    showEnd();
                }
            }
        };

        loop.start();
        root.requestFocus();
    }

    // ================= PAUSE MENU =================

    private void showPause() {
        if (pauseOverlay != null) return;

        pauseShade = new Rectangle(
                manager.getMap().pixelWidth(),
                manager.getMap().pixelHeight() + 42,
                Color.rgb(0, 0, 0, 0.75)
        );

        Label title = new Label("GAME PAUSED");
        title.setStyle(
                "-fx-font-size:42px;" +
                        "-fx-font-family:'Arial Black';" +
                        "-fx-text-fill:#facc15;"
        );

        Button resume = createPauseButton("RESUME");
        Button restart = createPauseButton("RESTART");
        Button menu = createPauseButton("MAIN MENU");

        // Tiếp tục chơi
        resume.setOnAction(e -> {
            manager.togglePause();
            hidePause();
            root.requestFocus();
        });

        // Chơi lại từ đầu
        restart.setOnAction(e -> {
            manager.restart();
            hidePause();
            last = 0;
            root.requestFocus();
        });

        // Quay về sảnh chờ
        menu.setOnAction(e -> {
            if (loop != null) loop.stop();

            SoundManager.stopBackgroundMusic();
            backToMenu.run();
        });

        pauseOverlay = new VBox(
                22,
                title,
                resume,
                restart,
                menu
        );

        pauseOverlay.setAlignment(Pos.CENTER);

        root.getChildren().addAll(pauseShade, pauseOverlay);
    }

    private void hidePause() {
        if (pauseOverlay != null) {
            root.getChildren().removeAll(pauseShade, pauseOverlay);

            pauseOverlay = null;
            pauseShade = null;
        }
    }

    private Button createPauseButton(String text) {
        Button button = new Button(text);

        button.setPrefSize(260, 55);
        button.setStyle(
                "-fx-background-color:linear-gradient(to bottom,#263D55,#142536);" +
                        "-fx-text-fill:white;" +
                        "-fx-font-size:18px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-background-radius:8;" +
                        "-fx-border-color:#facc15;" +
                        "-fx-border-width:2;" +
                        "-fx-border-radius:8;" +
                        "-fx-cursor:hand;"
        );

        button.setOnMouseEntered(e ->
                button.setStyle(
                        "-fx-background-color:linear-gradient(to bottom,#526D89,#263D55);" +
                                "-fx-text-fill:#facc15;" +
                                "-fx-font-size:18px;" +
                                "-fx-font-weight:bold;" +
                                "-fx-background-radius:8;" +
                                "-fx-border-color:#facc15;" +
                                "-fx-border-width:2;" +
                                "-fx-border-radius:8;" +
                                "-fx-cursor:hand;"
                )
        );

        button.setOnMouseExited(e ->
                button.setStyle(
                        "-fx-background-color:linear-gradient(to bottom,#263D55,#142536);" +
                                "-fx-text-fill:white;" +
                                "-fx-font-size:18px;" +
                                "-fx-font-weight:bold;" +
                                "-fx-background-radius:8;" +
                                "-fx-border-color:#facc15;" +
                                "-fx-border-width:2;" +
                                "-fx-border-radius:8;" +
                                "-fx-cursor:hand;"
                )
        );

        return button;
    }

    // ================= GAME OVER =================

    private void showEnd() {
        if (endOverlay != null) return;

        int currentScore = manager.getScore();
        int highScore = HighScoreManager.updateHighScore(currentScore);

        Label scoreLabel = new Label("YOUR SCORE: " + currentScore);
        scoreLabel.setStyle(
                "-fx-font-size:24px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:white;"
        );

        Label highScoreLabel = new Label("HIGH SCORE: " + highScore);
        highScoreLabel.setStyle(
                "-fx-font-size:22px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:#facc15;"
        );

        if (loop != null) loop.stop();

        Rectangle shade = new Rectangle(
                manager.getMap().pixelWidth(),
                manager.getMap().pixelHeight() + 42,
                Color.rgb(0, 0, 0, .72)
        );

        Label label = new Label(
                manager.getState() == GameState.WON
                        ? "YOU WIN!"
                        : "GAME OVER"
        );

        label.setStyle(
                "-fx-font-size:48px;" +
                        "-fx-font-weight:bold;" +
                        "-fx-text-fill:" +
                        (manager.getState() == GameState.WON
                                ? "#4ade80"
                                : "#fb7185") + ";"
        );

        Button restart = new Button("PLAY AGAIN");

        restart.setOnAction(e -> {
            manager.restart();

            root.getChildren().removeAll(endOverlay, shade);
            endOverlay = null;

            last = 0;
            start();
        });

        Button menu = new Button("MAIN MENU");

        menu.setOnAction(e -> {
            SoundManager.stopBackgroundMusic();
            backToMenu.run();
        });

        endOverlay = new VBox(
                18,
                label,
                scoreLabel,
                highScoreLabel,
                restart,
                menu
        );

        endOverlay.setAlignment(Pos.CENTER);
        root.getChildren().addAll(shade, endOverlay);
    }
}
