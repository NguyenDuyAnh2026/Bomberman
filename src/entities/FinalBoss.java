
package entities;

import java.io.InputStream;

import javafx.scene.image.Image;
import world.GameMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FinalBoss {

    public enum Phase {
        WATER, FIRE, LIGHTNING
    }

    public enum State {
        IDLE, SUMMON, TIRED, CAST_LIGHTNING
    }

    private final int col;
    private final int row;

    private Phase phase = Phase.WATER;
    private State state = State.IDLE;

    private int hp = 3;

    private double summonTimer = 5.0;
    private double tiredTimer = 0;
    private double damageCooldown = 0;
    private double animationTimer = 0;
    private double stateTimer = 0;
    private double lightningTimer = 0;

    private boolean defeated = false;
    private boolean waitingForFlameCasters = false;
    private boolean flameCastersSummoned = false;

    private final Random random = new Random();

    private BossSpriteSet sprites;

    private int animationIndex = 0;

    private final List<FlameCaster> summonedFlameCasters =
            new ArrayList<>();

    public FinalBoss(int col, int row) {
        this.col = col;
        this.row = row;
        sprites = BossSpriteSet.load(phase);
    }

    public void update(
            double dt,
            GameMap map,
            List<Enemy> enemies,
            int playerCol,
            int playerRow,
            List<LightningStrike> lightningStrikes
    ) {
        if (defeated) return;

        if (damageCooldown > 0) {
            damageCooldown = Math.max(0, damageCooldown - dt);
        }

        updateAnimation(dt);

        // Boss đang mệt
        if (state == State.TIRED) {
            tiredTimer -= dt;

            if (tiredTimer <= 0) {
                state = State.IDLE;

                // Cho phép triệu hồi FlameCaster ở đợt tiếp theo
                if (phase == Phase.FIRE || phase == Phase.LIGHTNING) {
                    flameCastersSummoned = false;
                }

                animationIndex = 0;
                animationTimer = 0;
            }

            return;
        }

        // Kết thúc animation SUMMON hoặc CAST_LIGHTNING
        if (state == State.SUMMON ||
                state == State.CAST_LIGHTNING) {

            stateTimer -= dt;

            if (stateTimer <= 0) {
                state = State.IDLE;
                animationIndex = 0;
                animationTimer = 0;
            }
        }

        // WATER: định kỳ triệu hồi enemy
        if (phase == Phase.WATER) {
            summonTimer -= dt;

            if (summonTimer <= 0 && state == State.IDLE) {
                BossSpawnSystem.summonEnemies(col, row, random, map, enemies, playerCol, playerRow);

                summonTimer = 5.0;

                state = State.SUMMON;
                stateTimer = 0.6;
                animationIndex = 0;
                animationTimer = 0;
            }
        }

        // FIRE và LIGHTNING: triệu hồi FlameCaster
        if (phase == Phase.FIRE || phase == Phase.LIGHTNING) {
            updateFirePhase(enemies);
        }

        // LIGHTNING: gọi sét ngẫu nhiên, không phụ thuộc trạng thái boss
        if (phase == Phase.LIGHTNING) {

            lightningTimer -= dt;

            if (lightningTimer <= 0) {

                BossSpawnSystem.castLightning(col, row, random, map, lightningStrikes);

                // Chỉ thay animation nếu boss không đang SUMMON
                // hoặc TIRED
                if (state != State.SUMMON &&
                        state != State.TIRED) {

                    state = State.CAST_LIGHTNING;
                    stateTimer = 0.6;

                    animationIndex = 0;
                    animationTimer = 0;
                }

                // Đợt sét tiếp theo sau 0.8 - 2 giây
                lightningTimer = 4.0 + random.nextDouble() * 1.2;
            }
        }
    }

    private void updateFirePhase(List<Enemy> enemies) {

        if (!flameCastersSummoned) {

            BossSpawnSystem.summonFlameCasters(col, row, enemies, summonedFlameCasters);

            flameCastersSummoned = true;
            waitingForFlameCasters = true;

            state = State.SUMMON;
            stateTimer = 0.6;
            animationIndex = 0;
            animationTimer = 0;

            return;
        }

        if (!waitingForFlameCasters) return;

        boolean stillAlive = false;

        for (FlameCaster caster : summonedFlameCasters) {
            if (enemies.contains(caster)) {
                stillAlive = true;
                break;
            }
        }

        if (!stillAlive) {
            waitingForFlameCasters = false;
            summonedFlameCasters.clear();

            state = State.TIRED;
            tiredTimer = 5.0;

            animationIndex = 0;
            animationTimer = 0;
        }
    }











    private void updateAnimation(double dt) {
        Image[] frames = getFramesForCurrentState();

        if (frames == null || frames.length == 0) return;

        animationTimer += dt;

        while (animationTimer >= 0.2) {
            animationTimer -= 0.2;
            animationIndex = (animationIndex + 1) % frames.length;
        }
    }

    private Image[] getFramesForCurrentState() {
        switch (state) {
            case SUMMON:
                return sprites.summonFrames;

            case TIRED:
                return sprites.tiredFrames;

            case CAST_LIGHTNING:
                return sprites.lightningFrames;

            default:
                return sprites.idleFrames;
        }
    }

    public void takeDamage() {
        if (defeated || damageCooldown > 0) return;

        // FIRE và LIGHTNING chỉ nhận sát thương khi TIRED
        if (phase != Phase.WATER && state != State.TIRED) {
            return;
        }

        hp--;
        damageCooldown = 0.5;

        if (hp <= 0) {
            nextPhase();
        }
    }

    private void nextPhase() {
        if (phase == Phase.WATER) {
            phase = Phase.FIRE;
            hp = 4;

        } else if (phase == Phase.FIRE) {
            phase = Phase.LIGHTNING;
            hp = 5;

        } else {
            defeated = true;
            hp = 0;
            return;
        }

        state = State.IDLE;

        summonTimer = 5.0;
        tiredTimer = 0;
        damageCooldown = 0.5;

        waitingForFlameCasters = false;
        flameCastersSummoned = false;
        summonedFlameCasters.clear();

        lightningTimer = 6.0;

        sprites = BossSpriteSet.load(phase);
    }

    public Image getCurrentImage() {
        Image[] frames = getFramesForCurrentState();

        if (frames == null || frames.length == 0) {
            return sprites.idleFrames[0];
        }

        return frames[animationIndex % frames.length];
    }

    public int getCol() {
        return col;
    }

    public int getRow() {
        return row;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        switch (phase) {
            case WATER:
                return 3;

            case FIRE:
                return 4;

            default:
                return 5;
        }
    }

    public Phase getPhase() {
        return phase;
    }

    public State getState() {
        return state;
    }

    public boolean isDefeated() {
        return defeated;
    }
}
