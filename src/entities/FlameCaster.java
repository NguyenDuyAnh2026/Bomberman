
package entities;

import javafx.scene.image.Image;

public class FlameCaster extends Enemy {
    private int lives = 3;
    private double damageCooldown = 0;

    public int getLives() {
        return lives;
    }

    public void takeDamage() {

        if (dying || damageCooldown > 0) {
            return;
        }

        lives--;
        damageCooldown = 0.5;

        if (lives <= 0) {
            startDying();
        }
    }
    public enum State {
        PATROL,//tuần tra
        CHASE,//đuổi theo
        PREPARE,//đứng yên cb phun lửa
        ATTACK//đang thực hiện đòn phun lửa
    }

    private State state = State.PATROL;

    private Direction direction = Direction.DOWN;

    private final int spawnCol;
    private final int spawnRow;

    private final int patrolRadius = 2;
    private final int detectionRadius = 5;

    private double prepareTimer = 0;
    private double attackTimer = 0;
    private double attackCooldown = 0;

    private static final double PREPARE_TIME = 0.7;
    private static final double ATTACK_TIME = 0.6;
    private static final double ATTACK_COOLDOWN = 2.0;

    private final Animation attackUp;
    private final Animation attackDown;
    private final Animation attackLeft;
    private final Animation attackRight;

    private Animation activeAttackAnimation;

    public FlameCaster(int col, int row) {

        super(col, row, "/images/flame_caster");

        spawnCol = col;
        spawnRow = row;

        attackUp = createAttackAnimation("up");
        attackDown = createAttackAnimation("down");
        attackLeft = createAttackAnimation("left");
        attackRight = createAttackAnimation("right");
    }

    private Animation createAttackAnimation(String dir) {

        return new Animation(
                new Image[]{
                        loadImage(
                                "/images/flame_caster/attack_"
                                        + dir + "_1.png"
                        ),
                        loadImage(
                                "/images/flame_caster/attack_"
                                        + dir + "_2.png"
                        )
                },
                0.15,
                true
        );
    }

    public void updateFlameCaster(
            double dt,
            int playerCol,
            int playerRow,
            boolean clearLineOfSight
    ) {
        damageCooldown -= dt;

        if (damageCooldown < 0) {
            damageCooldown = 0;
        }
        if (dying) {
            return;
        }

        attackCooldown -= dt;

        int dx = playerCol - col;
        int dy = playerRow - row;

        int distance = Math.abs(dx) + Math.abs(dy);

        // ===== PHÁT HIỆN NGƯỜI CHƠI =====

        if (state != State.PREPARE && state != State.ATTACK) {

            if (distance <= detectionRadius) {
                state = State.CHASE;
            } else {
                state = State.PATROL;
            }
        }

        // ===== CHUẨN BỊ PHUN LỬA =====

        if (state == State.PREPARE) {

            prepareTimer -= dt;

            updateAttackAnimation(dt);

            if (prepareTimer <= 0) {
                state = State.ATTACK;
                attackTimer = ATTACK_TIME;
                moving = false;
            }

            return;
        }

        // ===== ĐANG PHUN LỬA =====

        if (state == State.ATTACK) {

            moving = false;

            attackTimer -= dt;

            updateAttackAnimation(dt);

            if (attackTimer <= 0) {
                state = State.CHASE;
                attackCooldown = ATTACK_COOLDOWN;
            }

            return;
        }
        // ===== KIỂM TRA CÙNG HÀNG / CỘT =====

        if (attackCooldown <= 0) {

            if ((dx == 0 || dy == 0) && clearLineOfSight)  {

                if (distance > 0) {

                    if (dx > 0) direction = Direction.RIGHT;
                    else if (dx < 0) direction = Direction.LEFT;
                    else if (dy > 0) direction = Direction.DOWN;
                    else direction = Direction.UP;

                    state = State.PREPARE;
                    prepareTimer = PREPARE_TIME;

                    moving = false;

                    updateAttackAnimation(dt);

                    return;
                }
            }
        }

        // ===== DI CHUYỂN =====

        if (state == State.CHASE) {

            moveTowardPlayer(playerCol, playerRow);

        } else {

            patrol();
        }
    }

    private void moveTowardPlayer(
            int playerCol,
            int playerRow
    ) {

        if (moving) {
            return;
        }

        int dx = playerCol - col;
        int dy = playerRow - row;

        if (Math.abs(dx) > Math.abs(dy)) {

            if (dx > 0) moveTo(col + 1, row);
            else if (dx < 0) moveTo(col - 1, row);

        } else {

            if (dy > 0) moveTo(col, row + 1);
            else if (dy < 0) moveTo(col, row - 1);
        }
    }

    private void patrol() {

        if (moving || timer > 0) {
            return;
        }

        int[][] dirs = {
                {1, 0},
                {-1, 0},
                {0, 1},
                {0, -1}
        };

        int[] d = dirs[(int) (Math.random() * dirs.length)];

        int nx = col + d[0];
        int ny = row + d[1];

        if (Math.abs(nx - spawnCol) <= patrolRadius
                && Math.abs(ny - spawnRow) <= patrolRadius) {

            targetCol = nx;
            targetRow = ny;
            moving = true;
        }

        timer = 0.45;
    }

    private void moveTo(int nx, int ny) {

        targetCol = nx;
        targetRow = ny;
        moving = true;
    }

    private void updateAttackAnimation(double dt) {

        switch (direction) {

            case UP:
                activeAttackAnimation = attackUp;
                break;

            case DOWN:
                activeAttackAnimation = attackDown;
                break;

            case LEFT:
                activeAttackAnimation = attackLeft;
                break;

            case RIGHT:
                activeAttackAnimation = attackRight;
                break;
        }

        setAnimation(activeAttackAnimation);
        updateAnimation(dt);
    }


    public State getState() {
        return state;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Enemy.Direction direction) {
        this.direction = direction;
    }

    @Override
    public int getScoreValue() {
        return 500;
    }
}
