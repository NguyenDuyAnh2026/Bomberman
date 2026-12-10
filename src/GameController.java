
import core.GameManager;
import utils.SoundManager;
import core.GameState;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.StackPane;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.layout.VBox;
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
        pauseOverlay = GameOverlayFactory.pause(
                () -> { manager.togglePause(); hidePause(); root.requestFocus(); },
                () -> { manager.restart(); hidePause(); last = 0; root.requestFocus(); },
                () -> { if (loop != null) loop.stop(); SoundManager.stopBackgroundMusic(); backToMenu.run(); }
        );
        root.getChildren().addAll(pauseShade, pauseOverlay);
    }

    private void hidePause() {
        if (pauseOverlay != null) {
            root.getChildren().removeAll(pauseShade, pauseOverlay);

            pauseOverlay = null;
            pauseShade = null;
        }
    }

    // ================= GAME OVER =================

    private void showEnd() {
        if (endOverlay != null) return;
        int currentScore = manager.getScore();
        int highScore = HighScoreManager.updateHighScore(currentScore);
        if (loop != null) loop.stop();

        Rectangle shade = new Rectangle(
                manager.getMap().pixelWidth(),
                manager.getMap().pixelHeight() + 42,
                Color.rgb(0, 0, 0, .72)
        );
        endOverlay = GameOverlayFactory.end(
                manager, currentScore, highScore,
                () -> {
                    manager.restart();
                    root.getChildren().removeAll(endOverlay, shade);
                    endOverlay = null;
                    last = 0;
                    start();
                },
                () -> { SoundManager.stopBackgroundMusic(); backToMenu.run(); }
        );
        root.getChildren().addAll(shade, endOverlay);
    }
}
