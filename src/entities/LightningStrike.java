package entities;

import javafx.scene.image.Image;

public class LightningStrike {

    public enum State {
        WARNING, STRIKE, FINISHED
    }

    private final int col;
    private final int row;

    private State state = State.WARNING;
    private double timer = 0;
    private boolean damageApplied = false;

    private static final double WARNING_TIME = 1.5;
    private static final double STRIKE_TIME = 0.3;
    private static final Image WARNING_IMAGE =
            new Image(LightningStrike.class.getResourceAsStream(
                    "/images/lightning/warning.png"
            ));
    // 3 ảnh animation sét
    private static final Image[] STRIKE_IMAGES = {
            new Image(LightningStrike.class.getResourceAsStream("/images/lightning/strike_1.png")),
            new Image(LightningStrike.class.getResourceAsStream("/images/lightning/strike_2.png")),
            new Image(LightningStrike.class.getResourceAsStream("/images/lightning/strike_3.png"))
    };

    private int currentFrame = 0;
    private double animationTimer = 0;
    private static final double FRAME_DURATION = 0.1;

    public LightningStrike(int col, int row) {
        this.col = col;
        this.row = row;
    }

    public void update(double dt) {

        if (state == State.FINISHED) {
            return;
        }

        timer += dt;

        if (state == State.WARNING
                && timer >= WARNING_TIME) {

            state = State.STRIKE;
            timer = 0;
            currentFrame = 0;
            animationTimer = 0;

        } else if (state == State.STRIKE) {

            animationTimer += dt;

            if (animationTimer >= FRAME_DURATION) {
                animationTimer -= FRAME_DURATION;
                currentFrame = (currentFrame + 1) % STRIKE_IMAGES.length;
            }

            if (timer >= STRIKE_TIME) {
                state = State.FINISHED;
            }
        }
    }

    public Image getCurrentImage() {
        if (state == State.WARNING) {
            return WARNING_IMAGE;
        }

        if (state == State.STRIKE) {
            return STRIKE_IMAGES[currentFrame];
        }

        return null;
    }

    public boolean isStriking() {
        return state == State.STRIKE;
    }

    public boolean shouldDamagePlayer() {

        if (isStriking() && !damageApplied) {
            damageApplied = true;
            return true;
        }

        return false;
    }

    public boolean isFinished() {
        return state == State.FINISHED;
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }
    public boolean isWarning() {
        return state == State.WARNING;
    }

    public double getWarningProgress() {
        return Math.min(timer / WARNING_TIME, 1.0);
    }
    public State getState() {
        return state;
    }
}
