package core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import entities.Bomb;
import entities.Flame;
import entities.FireBreath;
import items.Pickup;
import world.GameMap;

/** Updates timed effects and detonates bombs; called once per gameplay tick. */
final class GameEffectsSystem {
    private GameEffectsSystem() { }

    static void update(double dt, GameMap map, List<Bomb> bombs,
            List<Flame> flames, List<FireBreath> fireBreaths,
            List<Pickup> pickups, Random random) {
        List<Bomb> expiredBombs = new ArrayList<>();
        Iterator<Bomb> bombIterator = bombs.iterator();
        while (bombIterator.hasNext()) {
            Bomb bomb = bombIterator.next();
            bomb.animationTimer += dt;
            bomb.timer -= dt;
            if (bomb.timer <= 0) {
                expiredBombs.add(bomb);
                bombIterator.remove();
            }
        }
        if (!expiredBombs.isEmpty()) {
            new BombSystem(map, bombs, flames, pickups, random)
                    .detonateBombs(expiredBombs);
        }

        Iterator<Flame> flameIterator = flames.iterator();
        while (flameIterator.hasNext()) {
            Flame flame = flameIterator.next();
            if (flame.delay > 0) {
                flame.delay -= dt;
                if (flame.delay < 0) flame.delay = 0;
            }
            if (flame.delay <= 0) {
                flame.timer -= dt;
                flame.animationTimer += dt;
                if (flame.timer <= 0) flameIterator.remove();
            }
        }

        Iterator<FireBreath> fireIterator = fireBreaths.iterator();
        while (fireIterator.hasNext()) {
            FireBreath fire = fireIterator.next();
            fire.update(dt);
            if (!fire.isActive()) fireIterator.remove();
        }
    }
}
