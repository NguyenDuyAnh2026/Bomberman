package core;

import entities.Bomb;
import entities.Flame;
import items.Pickup;
import utils.SoundManager;
import world.GameMap;
import java.util.*;

/** Xử lý vụ nổ bom, phá gạch và phản ứng nổ dây chuyền. */
public class BombSystem {
    private final GameMap map;
    private final List<Bomb> bombs;
    private final List<Flame> flames;
    private final List<Pickup> pickups;
    private final Random random;

    public BombSystem(GameMap map, List<Bomb> bombs, List<Flame> flames,
                      List<Pickup> pickups, Random random) {
        this.map = map;
        this.bombs = bombs;
        this.flames = flames;
        this.pickups = pickups;
        this.random = random;
    }

    public void detonateBombs(List<Bomb> initialBombs) {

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

}
