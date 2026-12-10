import javafx.animation.AnimationTimer;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;

public final class MenuEffects {
    private MenuEffects() { }

    public static AnimationTimer start(StackPane root) {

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

        AnimationTimer timer = new AnimationTimer() {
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
        timer.start();
        return timer;
    }
}
