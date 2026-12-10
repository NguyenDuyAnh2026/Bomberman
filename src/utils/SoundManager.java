
package utils;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public final class SoundManager {

    private static MediaPlayer backgroundPlayer;
    private static AudioClip bombSound;

    private static boolean musicEnabled = true;
    private static boolean soundEnabled = true;

    private SoundManager() {
    }

    // ================= BACKGROUND MUSIC =================

    public static void startBackgroundMusic() {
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
        if (backgroundPlayer != null) {
            backgroundPlayer.stop();
            backgroundPlayer.dispose();
            backgroundPlayer = null;
        }
    }

    public static void setMusicEnabled(boolean enabled) {
        musicEnabled = enabled;

        if (!enabled) {
            stopBackgroundMusic();
        }
    }

    public static boolean isMusicEnabled() {
        return musicEnabled;
    }

    // ================= SOUND EFFECTS =================

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }

    public static void playBomb() {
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
