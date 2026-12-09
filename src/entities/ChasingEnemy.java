
package entities;

import javafx.scene.image.Image;

public class ChasingEnemy extends Enemy {

    public static final Image IMAGE =
            loadImage("/images/chasing_enemy.png");

    public ChasingEnemy(int col, int row) {
        super(col, row, "/images/chasing_enemy");

        moveSpeed = 1.8;
        timer = 0;
    }

    @Override
    public int getScoreValue() {
        return 250;
    }
}
