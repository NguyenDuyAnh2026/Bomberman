
package entities;

import javafx.scene.image.Image;

public class Enemy extends MovingEntity {

    public double x, y;
    public double moveSpeed = 1.5;
    public int targetCol, targetRow;
    public boolean moving = false;
    public double timer = 0.3;

    public enum Direction {
        DOWN, UP, LEFT, RIGHT
    }

    public boolean dying = false;

    protected final Animation idleAnimation;
    protected final Animation walkDown;
    protected final Animation walkUp;
    protected final Animation walkLeft;
    protected final Animation walkRight;
    protected final Animation dieAnimation;

    private Animation activeAnimation;

    public static final Image IMAGE =
            loadImage("/images/enemy.png");

    protected static Image loadImage(String path) {
        var stream = Enemy.class.getResourceAsStream(path);

        if (stream == null) {
            throw new IllegalStateException(
                    "Không tìm thấy ảnh: " + path
            );
        }

        return new Image(stream);
    }

    public Enemy(int col, int row) {
        this(col, row, "/images/enemy");
    }

    protected Enemy(int col, int row, String imageFolder) {
        super(col, row);

        x = col;
        y = row;

        targetCol = col;
        targetRow = row;

        idleAnimation = new Animation(
                new Image[]{
                        loadImage(imageFolder + "/idle.png")
                },
                0.2,
                true
        );

        walkDown = createWalkAnimation(imageFolder, "down");
        walkUp = createWalkAnimation(imageFolder, "up");
        walkLeft = createWalkAnimation(imageFolder, "left");
        walkRight = createWalkAnimation(imageFolder, "right");

        dieAnimation = new Animation(
                new Image[]{
                        loadImage(imageFolder + "/die_1.png"),
                        loadImage(imageFolder + "/die_2.png"),
                        loadImage(imageFolder + "/die_3.png")
                },
                0.15,
                false
        );

        changeAnimation(idleAnimation);
    }

    private Animation createWalkAnimation(
            String folder,
            String direction
    ) {
        return new Animation(
                new Image[]{
                        loadImage(folder + "/walk_" + direction + "_1.png"),
                        loadImage(folder + "/walk_" + direction + "_2.png")
                },
                0.15,
                true
        );
    }

    private void changeAnimation(Animation animation) {
        if (activeAnimation != animation) {
            activeAnimation = animation;
            setAnimation(animation);
        }
    }

    public void updateEnemyAnimation(
            double deltaTime,
            boolean moving,
            Direction direction
    ) {
        if (dying) {
            updateAnimation(deltaTime);
            return;
        }

        if (!moving) {
            changeAnimation(idleAnimation);
        } else {
            switch (direction) {
                case DOWN:
                    changeAnimation(walkDown);
                    break;

                case UP:
                    changeAnimation(walkUp);
                    break;

                case LEFT:
                    changeAnimation(walkLeft);
                    break;

                case RIGHT:
                    changeAnimation(walkRight);
                    break;
            }
        }

        updateAnimation(deltaTime);
    }

    public void startDying() {
        if (dying) {
            return;
        }

        dying = true;
        moving = false;
        dieAnimation.reset();
        changeAnimation(dieAnimation);
    }

    public boolean isDeathAnimationFinished() {
        return dying && dieAnimation.isFinished();
    }

    public int getScoreValue() {
        return 100;
    }
}
