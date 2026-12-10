
package entities;

public class ChasingEnemy extends Enemy {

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
