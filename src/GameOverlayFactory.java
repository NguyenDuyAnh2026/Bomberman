import core.GameManager;
import core.GameState;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

/** Builds pause and end-of-game UI independently from the game loop controller. */
final class GameOverlayFactory {
    private GameOverlayFactory() { }

    static VBox pause(Runnable resume, Runnable restart, Runnable backToMenu) {
        Label title = new Label("GAME PAUSED");
        title.setStyle("-fx-font-size:42px;-fx-font-family:'Arial Black';-fx-text-fill:#facc15;");
        VBox overlay = new VBox(22, title,
                styledButton("RESUME", resume),
                styledButton("RESTART", restart),
                styledButton("MAIN MENU", backToMenu));
        overlay.setAlignment(Pos.CENTER);
        return overlay;
    }

    static VBox end(GameManager manager, int score, int highScore,
                    Runnable restart, Runnable backToMenu) {
        boolean won = manager.getState() == GameState.WON;
        Label result = new Label(won ? "YOU WIN!" : "GAME OVER");
        result.setStyle("-fx-font-size:48px;-fx-font-weight:bold;-fx-text-fill:" + (won ? "#4ade80" : "#fb7185") + ";");
        Label scoreLabel = new Label("YOUR SCORE: " + score);
        scoreLabel.setStyle("-fx-font-size:24px;-fx-font-weight:bold;-fx-text-fill:white;");
        Label highScoreLabel = new Label("HIGH SCORE: " + highScore);
        highScoreLabel.setStyle("-fx-font-size:22px;-fx-font-weight:bold;-fx-text-fill:#facc15;");
        VBox overlay = new VBox(18, result, scoreLabel, highScoreLabel,
                styledButton("PLAY AGAIN", restart), styledButton("MAIN MENU", backToMenu));
        overlay.setAlignment(Pos.CENTER);
        return overlay;
    }

    private static Button styledButton(String text, Runnable action) {
        Button button = new Button(text);
        String normal = "-fx-background-color:linear-gradient(to bottom,#263D55,#142536);-fx-text-fill:white;-fx-font-size:18px;-fx-font-weight:bold;-fx-background-radius:8;-fx-border-color:#facc15;-fx-border-width:2;-fx-border-radius:8;-fx-cursor:hand;";
        String hover = "-fx-background-color:linear-gradient(to bottom,#526D89,#263D55);-fx-text-fill:#facc15;-fx-font-size:18px;-fx-font-weight:bold;-fx-background-radius:8;-fx-border-color:#facc15;-fx-border-width:2;-fx-border-radius:8;-fx-cursor:hand;";
        button.setPrefSize(260, 55);
        button.setStyle(normal);
        button.setOnMouseEntered(e -> button.setStyle(hover));
        button.setOnMouseExited(e -> button.setStyle(normal));
        button.setOnAction(e -> action.run());
        return button;
    }
}
