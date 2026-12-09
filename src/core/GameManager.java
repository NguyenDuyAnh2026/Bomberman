package core;

import utils.SoundManager;
import entities.Bomber;
import entities.Bomb;
import entities.ChasingEnemy;
import entities.Enemy;
import utils.InputHandler;
import world.GameMap;
import javafx.scene.image.Image;
import world.MapLoader;
import entities.FlameCaster;
import entities.FireBreath;
import java.util.*;
import pathfinding.PathFinder;
import entities.FinalBoss;
import entities.LightningStrike;

public class GameManager {

    private GameMap map;
    private Bomber player;
    private FinalBoss finalBoss;

    private int currentLevel = 1;
    private int playerStartCol = 1;
    private int playerStartRow = 1;

    private final int MAX_LEVEL = 4;

    private int score = 0;

    // Điểm thưởng
    private static final int NORMAL_ENEMY_SCORE = 100;
    private static final int CHASING_ENEMY_SCORE = 250;

    // Điểm bị trừ khi mất một mạng
    private static final int DEATH_PENALTY = 200;

    private void addScore(int points) {
        score += points;
    }

    public int getScore() {
        return score;
    }

    private void loseLife() {
        player.lives--;
        score = Math.max(0, score - DEATH_PENALTY);

        resetPlayerPosition();

        if (player.lives <= 0) {
            state = GameState.LOST;
        }
    }

    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Bomb> bombs = new ArrayList<>();
    private final List<Flame> flames = new ArrayList<>();
    private final List<FireBreath> fireBreaths = new ArrayList<>();
    private final List<Pickup> pickups = new ArrayList<>();
    private final List<LightningStrike> lightningStrikes =
            new ArrayList<>();
    private GameState state = GameState.PLAYING;

    private double bombCooldown = 0;
    private double fireDamageCooldown = 0;
    private boolean spaceWasDown = false;

    private final Random random = new Random();

    public GameManager() {
        restart();
    }

    public void restart() {
        currentLevel = 1;
        score = 0;
        loadLevel("resources/map/map1.txt");
    }


    public void update(double dt, InputHandler input) {

        if (state != GameState.PLAYING) return;

        bombCooldown -= dt;
        fireDamageCooldown -= dt;

        // ===== DI CHUYỂN MƯỢT =====

        if (player.moveProgress < 1.0) {

            player.moveProgress += dt / player.moveSpeed;

            if (player.moveProgress > 1.0) {
                player.moveProgress = 1.0;
            }

            player.x = player.startX
                    + (player.col - player.startX)
                    * player.moveProgress;

            player.y = player.startY
                    + (player.row - player.startY)
                    * player.moveProgress;
        }

        if (player.moveProgress >= 1.0) {

            player.x = player.col;
            player.y = player.row;

            int dx = 0;
            int dy = 0;

            if (input.up()) {
                dy = -1;
            } else if (input.down()) {
                dy = 1;
            } else if (input.left()) {
                dx = -1;
            } else if (input.right()) {
                dx = 1;
            }

            if (dx != 0 || dy != 0) {

                int nx = player.col + dx;
                int ny = player.row + dy;

                if (map.isWalkable(nx, ny)
                        && !bombAt(nx, ny)
                        && !bossAt(nx, ny)) {

                    player.startX = player.x;
                    player.startY = player.y;

                    player.col = nx;
                    player.row = ny;

                    player.moveProgress = 0.0;

                    collectPickup(nx, ny);
                }
            }
        }

        // ===== ANIMATION NGƯỜI CHƠI =====

        boolean moving = player.moveProgress < 1.0;

        Bomber.Direction direction = Bomber.Direction.DOWN;

        if (moving) {

            double dx = player.col - player.startX;
            double dy = player.row - player.startY;

            if (dx > 0) {
                direction = Bomber.Direction.RIGHT;
            } else if (dx < 0) {
                direction = Bomber.Direction.LEFT;
            } else if (dy > 0) {
                direction = Bomber.Direction.DOWN;
            } else if (dy < 0) {
                direction = Bomber.Direction.UP;
            }
        }

        player.updateBomberAnimation(dt, moving, direction);

        // ===== ĐẶT BOM =====

        boolean space = input.space();

        if (space
                && !spaceWasDown
                && bombCooldown <= 0
                && bombs.size() < player.maxBombs
                && !bombAt(player.col, player.row)) {

            bombs.add(new Bomb(
                    player.col,
                    player.row,
                    player.flameRange
            ));

            bombCooldown = 0.25;
        }

        spaceWasDown = space;

        // ===== BOM NỔ =====

        List<Bomb> expiredBombs = new ArrayList<>();

        Iterator<Bomb> bombIterator = bombs.iterator();

        while (bombIterator.hasNext()) {

            Bomb b = bombIterator.next();

            b.animationTimer += dt;
            b.timer -= dt;

            if (b.timer <= 0) {
                expiredBombs.add(b);
                bombIterator.remove();
            }
        }

        if (!expiredBombs.isEmpty()) {
            detonateBombs(expiredBombs);
        }

        // ===== CẬP NHẬT LỬA BOM =====

        Iterator<Flame> flameIterator = flames.iterator();

        while (flameIterator.hasNext()) {

            Flame f = flameIterator.next();

            if (f.delay > 0) {
                f.delay -= dt;

                if (f.delay < 0) {
                    f.delay = 0;
                }
            }

            if (f.delay <= 0) {

                f.timer -= dt;
                f.animationTimer += dt;

                if (f.timer <= 0) {
                    flameIterator.remove();
                }
            }
        }

        // ===== CẬP NHẬT LỬA PHUN =====

        Iterator<FireBreath> fireIterator =
                fireBreaths.iterator();

        while (fireIterator.hasNext()) {

            FireBreath fire = fireIterator.next();

            fire.update(dt);

            if (!fire.isActive()) {
                fireIterator.remove();
            }
        }
        // ===== CẬP NHẬT FINAL BOSS =====

        if (finalBoss != null && !finalBoss.isDefeated()) {

            finalBoss.update(
                    dt,
                    map,
                    enemies,
                    (int) Math.round(player.x),
                    (int) Math.round(player.y),
                    lightningStrikes
            );
        }

    // ===== CẬP NHẬT SÉT =====

        Iterator<LightningStrike> lightningIterator =
                lightningStrikes.iterator();

        while (lightningIterator.hasNext()) {

            LightningStrike strike = lightningIterator.next();

            strike.update(dt);

            if (strike.isFinished()) {
                lightningIterator.remove();
            }
        }

        // ===== QUÁI DI CHUYỂN VÀ AI =====

        Iterator<Enemy> enemyIterator = enemies.iterator();

        while (enemyIterator.hasNext()) {

            Enemy e = enemyIterator.next();

            // Quái đang chết
            if (e.dying) {

                e.updateEnemyAnimation(
                        dt,
                        false,
                        Enemy.Direction.DOWN
                );

                if (e.isDeathAnimationFinished()) {
                    enemyIterator.remove();
                }

                continue;
            }

            e.timer -= dt;

            // ===== DI CHUYỂN MƯỢT =====

            // ===== DI CHUYỂN MƯỢT =====

// Nếu ô đích nằm trong vùng Boss thì hủy di chuyển
            if (e.moving && bossAt(e.targetCol, e.targetRow)) {
                e.moving = false;
                e.targetCol = e.col;
                e.targetRow = e.row;

                e.x = e.col;
                e.y = e.row;
            }

            if (e.moving) {

                double dx = e.targetCol - e.x;
                double dy = e.targetRow - e.y;

                double distance = Math.sqrt(dx * dx + dy * dy);
                double step = e.moveSpeed * dt;

                if (distance <= step) {

                    e.x = e.targetCol;
                    e.y = e.targetRow;

                    e.col = e.targetCol;
                    e.row = e.targetRow;

                    e.moving = false;

                } else {

                    e.x += dx / distance * step;
                    e.y += dy / distance * step;
                }
            }

            // ===== FLAME CASTER =====

            if (e instanceof FlameCaster) {

                FlameCaster caster = (FlameCaster) e;

                int playerCol = (int) Math.round(player.x);
                int playerRow = (int) Math.round(player.y);

                boolean clearLine = hasClearLineOfSight(
                        caster.col,
                        caster.row,
                        playerCol,
                        playerRow
                );
                caster.updateFlameCaster(
                        dt,
                        playerCol,
                        playerRow,
                        clearLine
                );
                Enemy.Direction casterDirection = caster.getDirection();

                if (caster.moving) {

                    if (caster.targetCol > caster.col) {
                        casterDirection = Enemy.Direction.RIGHT;

                    } else if (caster.targetCol < caster.col) {
                        casterDirection = Enemy.Direction.LEFT;

                    } else if (caster.targetRow > caster.row) {
                        casterDirection = Enemy.Direction.DOWN;

                    } else if (caster.targetRow < caster.row) {
                        casterDirection = Enemy.Direction.UP;
                    }
                }

                caster.setDirection(casterDirection);

                if (caster.getState() != FlameCaster.State.PREPARE
                        && caster.getState() != FlameCaster.State.ATTACK) {

                    caster.updateEnemyAnimation(
                            dt,
                            caster.moving,
                            caster.getDirection()
                    );
                }

                // Kiểm tra ô đích trước khi di chuyển
                if (caster.moving) {

                    int nx = caster.targetCol;
                    int ny = caster.targetRow;

                    if (!map.isWalkable(nx, ny)
                            || bombAt(nx, ny)
                            || bossAt(nx, ny)) {

                        caster.moving = false;
                        caster.targetCol = caster.col;
                        caster.targetRow = caster.row;
                    }
                }

                // Tạo luồng lửa khi kết thúc chuẩn bị
                if (caster.getState() == FlameCaster.State.ATTACK) {

                    FireBreath.Direction fireDirection =
                            FireBreath.Direction.valueOf(
                                    caster.getDirection().name()
                            );

                    fireBreaths.add(
                            new FireBreath(
                                    map,
                                    caster.col,
                                    caster.row,
                                    fireDirection,
                                    3
                            )
                    );
                }

                // Không ghi đè animation phun lửa
                if (caster.getState() != FlameCaster.State.PREPARE
                        && caster.getState() != FlameCaster.State.ATTACK) {

                    caster.updateEnemyAnimation(
                            dt,
                            caster.moving,
                            caster.getDirection()
                    );
                }

                continue;
            }

            // ===== CHASING ENEMY =====

            if (!e.moving && e.timer <= 0) {

                if (e instanceof ChasingEnemy) {

                    int playerCol = (int) Math.round(player.x);
                    int playerRow = (int) Math.round(player.y);

                    List<int[]> path = PathFinder.findPath(
                            map,
                            e.col,
                            e.row,
                            playerCol,
                            playerRow
                    );

                    if (!path.isEmpty()) {

                        int[] nextStep = path.get(0);

                        int nx = nextStep[0];
                        int ny = nextStep[1];

                        if (map.isWalkable(nx, ny)
                                && !bombAt(nx, ny)
                                && !bossAt(nx, ny)) {

                            e.targetCol = nx;
                            e.targetRow = ny;
                            e.moving = true;
                        }
                    }

                    e.timer = 0.2;

                } else {

                    // ===== ENEMY DI CHUYỂN NGẪU NHIÊN =====

                    int[][] dirs = {
                            {1, 0},
                            {-1, 0},
                            {0, 1},
                            {0, -1}
                    };

                    int[] d = dirs[random.nextInt(4)];

                    int nx = e.col + d[0];
                    int ny = e.row + d[1];
                    if (map.isWalkable(nx, ny)
                            && !bombAt(nx, ny)
                            && !bossAt(nx, ny)) {

                        e.targetCol = nx;
                        e.targetRow = ny;
                        e.moving = true;
                    }

                    e.timer = 0.45 + random.nextDouble() * 0.4;
                }
            }

            // ===== ANIMATION QUÁI THƯỜNG =====

            Enemy.Direction enemyDirection = Enemy.Direction.DOWN;

            if (e.moving) {

                if (e.targetCol > e.col) {
                    enemyDirection = Enemy.Direction.RIGHT;

                } else if (e.targetCol < e.col) {
                    enemyDirection = Enemy.Direction.LEFT;

                } else if (e.targetRow > e.row) {
                    enemyDirection = Enemy.Direction.DOWN;

                } else if (e.targetRow < e.row) {
                    enemyDirection = Enemy.Direction.UP;
                }
            }

            e.updateEnemyAnimation(
                    dt,
                    e.moving,
                    enemyDirection
            );
        }

        // ===== LỬA BOM GÂY SÁT THƯƠNG =====

        for (Flame f : flames) {


            if (!f.isActive()) {
                continue;
            }

            if (player.col == f.col && player.row == f.row) {
                loseLife();

                if (state == GameState.LOST) {
                    return;
                }
            }
            // Boss chiếm vùng 3x3 ô
            if (finalBoss != null
                    && !finalBoss.isDefeated()
                    && f.col >= finalBoss.getCol()
                    && f.col < finalBoss.getCol() + 3
                    && f.row >= finalBoss.getRow()
                    && f.row < finalBoss.getRow() + 3) {

                finalBoss.takeDamage();
            }
            for (Enemy e : enemies) {
                if (e.dying || e.col != f.col || e.row != f.row) {
                    continue;
                }

                if (e instanceof FlameCaster) {
                    ((FlameCaster) e).takeDamage();

                    if (e.dying) {
                        addScore(e.getScoreValue());
                    }
                } else {
                    e.startDying();
                    addScore(e.getScoreValue());
                }
            }
        }

        // ===== SÉT GÂY SÁT THƯƠNG =====

        for (LightningStrike strike : lightningStrikes) {

            if (strike.shouldDamagePlayer()
                    && player.col == strike.getCol()
                    && player.row == strike.getRow()
                    && fireDamageCooldown <= 0) {

                player.lives--;

                fireDamageCooldown = 1.0;

                resetPlayerPosition();

                if (player.lives <= 0) {
                    state = GameState.LOST;
                    return;
                }
            }
        }

        // ===== LỬA PHUN GÂY SÁT THƯƠNG =====

        if (fireDamageCooldown <= 0) {

            boolean playerHit = false;

            int playerCol = (int) Math.round(player.x);
            int playerRow = (int) Math.round(player.y);

            for (FireBreath fire : fireBreaths) {

                if (!fire.isActive()) {
                    continue;
                }

                for (FireBreath.Segment segment : fire.getSegments()) {

                    if (segment.col == playerCol
                            && segment.row == playerRow) {

                        playerHit = true;
                        break;
                    }
                }

                if (playerHit) {
                    break;
                }
            }

            if (playerHit) {
                fireDamageCooldown = 1.0;
                loseLife();

                if (state == GameState.LOST) {
                    return;
                }
            }
        }

        // ===== QUÁI CHẠM NGƯỜI CHƠI =====

        for (Enemy enemy : enemies) {

            if (enemy.dying) {
                continue;
            }

            if (enemy.col == player.col && enemy.row == player.row) {
                loseLife();

                if (state == GameState.LOST) {
                    return;
                }

                break;
            }
        }

        // ===== CHUYỂN MÀN =====

        boolean bossDefeated;

        if (currentLevel == MAX_LEVEL) {
            bossDefeated = finalBoss != null && finalBoss.isDefeated();
        } else {
            bossDefeated = finalBoss == null || finalBoss.isDefeated();
        }

        if (enemies.isEmpty()
                && bossDefeated
                && player.col == map.portalCol()
                && player.row == map.portalRow()) {

            nextLevel();
            return;
        }
    }


    private void resetPlayerPosition() {
        player.col = playerStartCol;
        player.row = playerStartRow;

        player.x = playerStartCol;
        player.y = playerStartRow;

        player.startX = playerStartCol;
        player.startY = playerStartRow;

        player.moveProgress = 1.0;
    }

    private boolean bombAt(int c, int r) {
        return bombs.stream().anyMatch(
                b -> b.col == c && b.row == r
        );
    }
    private boolean bossAt(int c, int r) {

        if (finalBoss == null || finalBoss.isDefeated()) {
            return false;
        }

        return c >= finalBoss.getCol()
                && c < finalBoss.getCol() + 3
                && r >= finalBoss.getRow()
                && r < finalBoss.getRow() + 3;
    }
    private boolean hasClearLineOfSight(
            int startCol,
            int startRow,
            int targetCol,
            int targetRow
    ) {
        // Chỉ tấn công khi cùng hàng hoặc cùng cột
        if (startCol != targetCol && startRow != targetRow) {
            return false;
        }

        // Người chơi đứng cùng ô với quái
        if (startCol == targetCol && startRow == targetRow) {
            return false;
        }

        int dx = Integer.signum(targetCol - startCol);
        int dy = Integer.signum(targetRow - startRow);

        int x = startCol + dx;
        int y = startRow + dy;

        while (x != targetCol || y != targetRow) {

            char tile = map.get(x, y);

            if (tile == '#' || tile == 'B') {
                return false;
            }

            x += dx;
            y += dy;
        }

        return true;
    }


// ===== XỬ LÝ NỔ BOM VÀ CHAIN REACTION =====

    private void detonateBombs(List<Bomb> initialBombs) {

        Queue<Bomb> queue = new ArrayDeque<>();
        Set<Bomb> scheduledBombs = new HashSet<>();

        // Đưa những bom ban đầu vào hàng đợi
        for (Bomb b : initialBombs) {
            if (scheduledBombs.add(b)) {
                queue.add(b);
            }
        }

        // Xử lý lần lượt các bom trong hàng đợi
        while (!queue.isEmpty()) {

            Bomb b = queue.poll();

            explode(b, queue, scheduledBombs);
        }

        // Xóa tất cả bom đã phát nổ khỏi danh sách
        bombs.removeAll(scheduledBombs);
    }


    // Tìm bom tại một tọa độ
    private Bomb findBombAt(int col, int row) {

        for (Bomb b : bombs) {
            if (b.col == col && b.row == row) {
                return b;
            }
        }

        return null;
    }


    // Xử lý vùng nổ của một quả bom
    private void explode(
            Bomb b,
            Queue<Bomb> queue,
            Set<Bomb> scheduledBombs
    ) {

        SoundManager.playBomb();

        // Tâm vụ nổ
        addFlame(
                b.col, b.row, 0,
                Flame.Type.CENTER,
                Flame.Direction.NONE
        );

        int[][] dirs = {
                {1, 0},    // Phải
                {-1, 0},   // Trái
                {0, 1},    // Xuống
                {0, -1}    // Lên
        };

        Flame.Direction[] directions = {
                Flame.Direction.RIGHT,
                Flame.Direction.LEFT,
                Flame.Direction.DOWN,
                Flame.Direction.UP
        };

        for (int dirIndex = 0; dirIndex < dirs.length; dirIndex++) {

            int[] d = dirs[dirIndex];
            Flame.Direction direction = directions[dirIndex];

            for (int i = 1; i <= b.range; i++) {

                int x = b.col + d[0] * i;
                int y = b.row + d[1] * i;

                char tile = map.get(x, y);

                // Gặp tường cứng: dừng nhánh lửa
                if (tile == '#') {
                    break;
                }

                // Kiểm tra xem đây có phải đầu nhánh lửa không
                int nextX = x + d[0];
                int nextY = y + d[1];

                char nextTile = map.get(nextX, nextY);

                boolean isEnd =
                        i == b.range
                                || nextTile == '#'
                                || nextTile == 'B';

                Flame.Type type = Flame.Type.BODY;

                // Tạo lửa, delay tăng theo khoảng cách
                addFlame(
                        x, y, i * 0.025,
                        type,
                        direction
                );

                // Kích nổ bom khác nếu bị lửa chạm
                Bomb otherBomb = findBombAt(x, y);

                if (otherBomb != null
                        && scheduledBombs.add(otherBomb)) {

                    queue.add(otherBomb);
                }

                // Gặp Brick: phá gạch và dừng nhánh
                if (tile == 'B') {

                    map.set(x, y, '.');

                    if (random.nextDouble() < 0.35) {

                        String[] types = {
                                "BOMB",
                                "FLAME",
                                "SPEED",
                                "LIFE"
                        };

                        pickups.add(new Pickup(
                                x,
                                y,
                                types[random.nextInt(types.length)]
                        ));
                    }

                    break;
                }
            }
        }
    }

    private void addFlame(int c, int r, double delay,
                          Flame.Type type, Flame.Direction direction) {

        flames.add(new Flame(c, r, delay, type, direction));
    }

    private void collectPickup(int c, int r) {
        Iterator<Pickup> it = pickups.iterator();

        while (it.hasNext()) {
            Pickup p = it.next();

            if (p.col == c && p.row == r) {
                SoundManager.playPickup();

                switch (p.type) {
                    case "BOMB":
                        player.maxBombs++;
                        break;

                    case "FLAME":
                        player.flameRange++;
                        break;

                    case "SPEED":
                        player.moveSpeed = Math.max(
                                0.07,
                                player.moveSpeed - 0.015
                        );
                        break;

                    case "LIFE":
                        player.lives++;
                        break;
                }

                it.remove();
            }
        }
    }

    public GameMap getMap() {
        return map;
    }

    public Bomber getPlayer() {
        return player;
    }

    public List<Enemy> getEnemies() {
        return enemies;
    }

    public List<Bomb> getBombs() {
        return bombs;
    }

    public List<Flame> getFlames() {
        return flames;
    }

    public List<FireBreath> getFireBreaths() {
        return fireBreaths;
    }

    public List<Pickup> getPickups() {
        return pickups;
    }

    public GameState getState() {
        return state;
    }
    public FinalBoss getFinalBoss() {
        return finalBoss;
    }

    public List<LightningStrike> getLightningStrikes() {
        return lightningStrikes;
    }

    public void togglePause() {
        if (state == GameState.PLAYING) {
            state = GameState.PAUSED;
        } else if (state == GameState.PAUSED) {
            state = GameState.PLAYING;
        }
    }

    public static class Flame {

        // ===== FLAME TYPE =====

        public enum Type {
            CENTER, BODY
        }

        // ===== FLAME DIRECTION =====
        public enum Direction {
            NONE, LEFT, RIGHT, UP, DOWN
        }

        // ===== EXPLOSION ANIMATION FRAMES =====
        public static final Image[] CENTER_FRAMES =
                loadFrames("/images/explosion/center/");

        public static final Image[] HORIZONTAL_FRAMES =
                loadFrames("/images/explosion/horizontal/");

        public static final Image[] VERTICAL_FRAMES =
                loadFrames("/images/explosion/vertical/");

        // ===== LOAD 4 FRAMES =====
        private static Image[] loadFrames(String folder) {

            Image[] frames = new Image[4];

            for (int i = 0; i < 4; i++) {

                String path = folder + "frame" + (i + 1) + ".png";

                frames[i] = new Image(
                        Flame.class.getResourceAsStream(path)
                );
            }

            return frames;
        }

        // ===== FLAME POSITION & STATE =====
        public final int col, row;

        public final Type type;
        public final Direction direction;

        public double delay;
        public double timer = 0.45;
        public double animationTimer = 0;

        // ===== CONSTRUCTOR =====
        public Flame(int col, int row, double delay,
                     Type type, Direction direction) {

            this.col = col;
            this.row = row;
            this.delay = delay;
            this.type = type;
            this.direction = direction;
        }

        // ===== CHECK FLAME ACTIVE =====
        public boolean isActive() {
            return delay <= 0;
        }

        // ===== GET CURRENT ANIMATION FRAME =====
        public Image getCurrentFrame() {

            int frameIndex = (int) (animationTimer / 0.08) % 4;

            switch (type) {

                case CENTER:
                    return CENTER_FRAMES[frameIndex];

                case BODY:
                    if (direction == Direction.LEFT
                            || direction == Direction.RIGHT) {

                        return HORIZONTAL_FRAMES[frameIndex];
                    }

                    return VERTICAL_FRAMES[frameIndex];

                default:
                    return CENTER_FRAMES[0];
            }
        }
    }
    // ===== LOAD LEVEL =====

    private void loadLevel(String filePath) {
        char[][] data = MapLoader.loadMap(filePath);

        map = new GameMap(data, currentLevel);
        fireBreaths.clear();
        enemies.clear();
        bombs.clear();
        flames.clear();
        pickups.clear();
        finalBoss = null;
        lightningStrikes.clear();
        player = null;

        for (int row = 0; row < data.length; row++) {
            for (int col = 0; col < data[row].length; col++) {

                char tile = data[row][col];

                switch (tile) {
                    case 'P':
                        player = new Bomber(col, row);

                        playerStartCol = col;
                        playerStartRow = row;
                        break;

                    case 'E':
                        enemies.add(new Enemy(col, row));
                        break;

                    case 'C':
                        enemies.add(new ChasingEnemy(col, row));
                        break;
                    case 'F':
                        enemies.add(new FlameCaster(col, row));
                        break;
                    case 'D':
                        finalBoss = new FinalBoss(col, row);
                        break;
                }
            }
        }

        if (player == null) {
            throw new RuntimeException(
                    "Map không có vị trí Player: " + filePath
            );
        }

        bombCooldown = 0;
        spaceWasDown = false;

        state = GameState.PLAYING;
    }

    public void nextLevel() {
        if (currentLevel >= MAX_LEVEL) {
            state = GameState.WON;
            return;
        }

        currentLevel++;

        loadLevel(
                "resources/map/map" + currentLevel + ".txt"
        );
    }

    public static class Pickup {

        public static final Image BOMB_IMAGE = new Image(
                Pickup.class.getResourceAsStream("/images/bombup.png")
        );

        public static final Image FLAME_IMAGE = new Image(
                Pickup.class.getResourceAsStream("/images/flameup.png")
        );

        public static final Image SPEED_IMAGE = new Image(
                Pickup.class.getResourceAsStream("/images/speedup.png")
        );

        public static final Image LIFE_IMAGE = new Image(
                Pickup.class.getResourceAsStream("/images/lifeup.png")
        );

        public final int col, row;
        public final String type;

        public Pickup(int c, int r, String t) {
            col = c;
            row = r;
            type = t;
        }

        public Image getImage() {
            switch (type) {
                case "BOMB":
                    return BOMB_IMAGE;
                case "FLAME":
                    return FLAME_IMAGE;
                case "SPEED":
                    return SPEED_IMAGE;
                case "LIFE":
                    return LIFE_IMAGE;
                default:
                    return null;
            }
        }
    }
}
