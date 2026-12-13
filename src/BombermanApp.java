import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import core.GameManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage; //Cửa sổ ứng dụng chính trong JavaFX chứa các Scene (màn hình/cảnh diễn) và hiển thị giao diện ra màn hình.
import javafx.animation.AnimationTimer;
import utils.SoundManager;
import javafx.scene.layout.VBox;

public class BombermanApp extends Application {

    private Stage stage;
    private AnimationTimer menuEffects;
    private MediaPlayer menuMusic;

    // phát nhạc
    private void playMenuMusic() {
        if (!SoundManager.isMusicEnabled()) {
            return;
        }

        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }

        java.net.URL musicUrl = getClass().getResource("/sounds/background.mp3");

        if (musicUrl == null) {
            System.out.println("Cannot find menu music!");
            return;
        }

        Media media = new Media(musicUrl.toExternalForm());
        menuMusic = new MediaPlayer(media);
        menuMusic.setCycleCount(MediaPlayer.INDEFINITE);
        menuMusic.setVolume(0.35);
        menuMusic.play();
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;

        showMenu();

        stage.setTitle("Bomberman");
        stage.show();
    }

    private void showMenu() {

        SoundManager.stopBackgroundMusic();

        playMenuMusic();

        StackPane root = new StackPane();

        // Background
        java.net.URL imageUrl = getClass().getResource("/images/menu_bg_clean.png");

        if (imageUrl != null) {
            ImageView bg = new ImageView(
                    new Image(imageUrl.toExternalForm())
            );

            bg.setPreserveRatio(false); //ko giữ nguyên tỷ lệ chiều dài rộng của ảnh
            bg.fitWidthProperty().bind(root.widthProperty());
            bg.fitHeightProperty().bind(root.heightProperty());

            root.getChildren().add(bg);
        } else {
            root.setStyle("-fx-background-color: #111827;");
        }

        // Dark overlay nhẹ
        Rectangle overlay = new Rectangle();
        overlay.widthProperty().bind(root.widthProperty());
        overlay.heightProperty().bind(root.heightProperty());
        overlay.setFill(Color.rgb(0, 0, 0, 0.12));

        root.getChildren().add(overlay);
        if (menuEffects != null) menuEffects.stop();
        menuEffects = MenuEffects.start(root);

        // Menu buttons
        Button play = MenuButtonFactory.create("▶  PLAY GAME", "#087C35", "#39F779");
        Button guide = MenuButtonFactory.create("HOW TO PLAY", "#263D55", "#8BB8D9");
        Button settings = MenuButtonFactory.create("⚙  SETTINGS", "#263D55", "#8BB8D9");
        Button exit = MenuButtonFactory.create("✕  EXIT", "#A31320", "#FF4545");
        play.setOnAction(e -> startGame());
        guide.setOnAction(e -> GuideDialog.show());
        settings.setOnAction(e -> showSettings());
        exit.setOnAction(e -> Platform.exit());

        VBox menu = new VBox(18, play, guide, settings, exit);//node theo chiều dọc
        menu.setAlignment(Pos.CENTER);//
        menu.setPadding(new Insets(20));
        menu.setMaxWidth(340);

        StackPane.setAlignment(menu, Pos.CENTER_RIGHT);
        StackPane.setMargin(menu, new Insets(60, 195, 0, 0));
        root.getChildren().add(menu);

        stage.setScene(new Scene(root, 1200, 800));
    }



    private void stopMenuMusic() {
        if (menuMusic != null) menuMusic.stop();
    }

    private void showSettings() {
        SettingsScreen.show(stage, this::playMenuMusic, this::stopMenuMusic, this::showMenu);
    }

    private void startGame() {

        if (menuEffects != null) menuEffects.stop();

        // dung hieu ung sanh cho
        if (menuMusic != null) {
            menuMusic.stop();
            menuMusic.dispose();
            menuMusic = null;
        }

        GameManager manager = new GameManager();

        GameController controller = new GameController(
                manager,
                this::showMenu
        );

        stage.setScene(new Scene(controller.getRoot()));
        controller.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
