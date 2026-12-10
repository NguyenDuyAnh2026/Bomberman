import core.GameManager;
import javafx.scene.canvas.Canvas;

/** Canvas wrapper; drawing logic lives in GameRenderer. */
public class GameView extends Canvas {
    private final GameRenderer renderer;

    public GameView(GameManager game) {
        super(game.getMap().pixelWidth(), game.getMap().pixelHeight() + 42);
        renderer = new GameRenderer(game, this);
        render();
    }

    public void render() {
        renderer.render();
    }
}
