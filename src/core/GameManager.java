package core;

import entities.Bomber;
import entities.Bomb;
import entities.Enemy;
import utils.InputHandler;
import world.GameMap;
import entities.FlameCaster;
import entities.FireBreath;
import java.util.*;
import entities.FinalBoss;
import entities.LightningStrike;
import entities.Flame;
import items.Pickup;

public class GameManager {

    private GameMap map;
    private Bomber player;
    private FinalBoss finalBoss;

    private int currentLevel = 1;
    private int playerStartCol = 1;
    private int playerStartRow = 1;

    private static final int MAX_LEVEL = 4;

    private int score = 0;

    // Điểm bị trừ khi mất một mạng
    private static final int DEATH_PENALTY = 200;

    private void addScore(int points) {
        score += points;
    }

    public int getScore() {
        return score;
    }

    // su lys khi mat mang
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
        loadLevel("map/map1.txt");
    }


    public void update(double dt, InputHandler input) {

        if (state != GameState.PLAYING) return;

        bombCooldown -= dt;
        fireDamageCooldown -= dt;

        PlayerMovementSystem.update(dt, map, player, input, bombs,
                finalBoss, pickups);

        // ===== ĐẶT BOM =====

        boolean space = input.space();

        if (space
                && !spaceWasDown
                && bombCooldown <= 0
                && bombs.size() < player.maxBombs
                && !CollisionChecker.bombAt(bombs, player.col, player.row)) {

            bombs.add(new Bomb(
                    player.col,
                    player.row,
                    player.flameRange
            ));

            bombCooldown = 0.25;
        }

        spaceWasDown = space;

        GameEffectsSystem.update(dt, map, bombs, flames, fireBreaths, pickups, random);

        EnemySystem.update(dt, map, player, enemies, finalBoss, bombs,
                fireBreaths, lightningStrikes, random);

        GameCombatSystem.Result combatResult = GameCombatSystem.resolve(
                player, finalBoss, enemies, flames, lightningStrikes,
                fireBreaths, fireDamageCooldown,
                this::loseLife, this::resetPlayerPosition, this::addScore);

        fireDamageCooldown = combatResult.fireDamageCooldown;
        if (combatResult.gameOver) {
            state = GameState.LOST;
            return;
        }

        // ===== CHUYỂN MÀN =====

        if (LevelProgressionSystem.canAdvance(
                currentLevel, MAX_LEVEL, enemies, finalBoss, player, map)) {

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


    // ===== LOAD LEVEL =====

    private void loadLevel(String filePath) {
        LevelLoaderSystem.LevelData levelData =
                LevelLoaderSystem.load(filePath, currentLevel);

        map = levelData.map;
        player = levelData.player;
        finalBoss = levelData.finalBoss;
        enemies.clear();
        enemies.addAll(levelData.enemies);
        bombs.clear();
        flames.clear();
        fireBreaths.clear();
        pickups.clear();
        lightningStrikes.clear();

        playerStartCol = levelData.playerStartCol;
        playerStartRow = levelData.playerStartRow;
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
                "map/map" + currentLevel + ".txt"
        );
    }


}
