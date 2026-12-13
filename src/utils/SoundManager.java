package utils;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class SoundManager {

    private static final SoundManager INSTANCE = new SoundManager();

    private MediaPlayer backgroundPlayer;
    private AudioClip bombSound;

    private boolean musicEnabled = true;
    private boolean soundEnabled = true;

    private SoundManager() {
    }

    public static SoundManager getInstance() {
        return INSTANCE;
    }

    // ================= BACKGROUND MUSIC =================

    public static void startBackgroundMusic() {
        INSTANCE.startBackgroundMusicInternal();
    }

    private void startBackgroundMusicInternal() {
        if (!musicEnabled) return;

        if (backgroundPlayer != null) {
            if (backgroundPlayer.getStatus()
                    != MediaPlayer.Status.PLAYING) {
                backgroundPlayer.play();
            }
            return;
        }

        java.net.URL musicUrl =
                SoundManager.class.getResource("/sounds/music.mp3");

        if (musicUrl == null) {
            System.out.println("Cannot find background music!");
            return;
        }

        Media media = new Media(musicUrl.toExternalForm());
        backgroundPlayer = new MediaPlayer(media);

        backgroundPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        backgroundPlayer.setVolume(0.3);
        backgroundPlayer.play();
    }

    public static void stopBackgroundMusic() {
        INSTANCE.stopBackgroundMusicInternal();
    }

    private void stopBackgroundMusicInternal() {
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.dispose();
            backgroundPlayer = null;
        }
    }

    public static void setMusicEnabled(boolean enabled) {
        INSTANCE.setMusicEnabledInternal(enabled);
    }

    private void setMusicEnabledInternal(boolean enabled) {
        musicEnabled = enabled;

        if (!enabled) {
            stopBackgroundMusicInternal();
        }
    }

    public static boolean isMusicEnabled() {
        return INSTANCE.musicEnabled;
    }

    // ================= SOUND EFFECTS =================

    public static void setSoundEnabled(boolean enabled) {
        INSTANCE.soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return INSTANCE.soundEnabled;
    }

    public static void playBomb() {
        INSTANCE.playBombInternal();
    }

    private void playBombInternal() {
        if (!soundEnabled) return;

        if (bombSound == null) {
            java.net.URL soundUrl =
                    SoundManager.class.getResource("/sounds/soundOfBom.wav");

            if (soundUrl == null) {
                System.out.println("Cannot find bomb sound!");
                return;
            }

            bombSound = new AudioClip(soundUrl.toExternalForm());
            bombSound.setVolume(0.4);
        }

        bombSound.play();
    }

    public static void playPickup() {
        INSTANCE.playPickupInternal();
    }

    private void playPickupInternal() {
        if (!soundEnabled) return;

        java.net.URL soundUrl =
                SoundManager.class.getResource("/sounds/pickup.wav");

        if (soundUrl == null) {
            System.out.println("Cannot find pickup sound!");
            return;
        }

        AudioClip pickupSound = new AudioClip(soundUrl.toExternalForm());
        pickupSound.setVolume(0.4);
        pickupSound.play();
    }
}
