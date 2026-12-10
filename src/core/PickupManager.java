package core;

import entities.Bomber;
import items.Pickup;
import utils.SoundManager;
import java.util.Iterator;
import java.util.List;

/** Quản lý việc nhặt và áp dụng hiệu ứng vật phẩm. */
public class PickupManager {
    private final Bomber player;
    private final List<Pickup> pickups;

    public PickupManager(Bomber player, List<Pickup> pickups) {
        this.player = player;
        this.pickups = pickups;
    }

    public void collectAt(int c, int r) {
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

}
