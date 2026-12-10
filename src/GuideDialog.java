import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

public final class GuideDialog {
    private GuideDialog() { }

    public static void show() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("How to Play");
        alert.setHeaderText(null);

        Label title = new Label("HOW TO PLAY");
        title.setStyle(
                "-fx-font-size:32px;" +
                        "-fx-font-family:'Arial Black';" +
                        "-fx-text-fill:#facc15;"
        );

        Label controls = new Label(
                "⌨️  CONTROLS\n\n" +
                        "W / A / S / D       Move character\n" +
                        "ARROW KEYS          Move character\n" +
                        "SPACE               Place bomb\n" +
                        "P                   Pause / Resume\n" +
                        "R                   Restart game"
        );

        controls.setStyle(
                "-fx-font-size:15px;" +
                        "-fx-text-fill:white;" +
                        "-fx-line-spacing:7px;"
        );

        Label gameplay = new Label(
                "⚔️  GAMEPLAY\n\n" +
                        "• Destroy bricks to explore the map.\n" +
                        "• Avoid bomb explosions and enemy attacks.\n" +
                        "• Use chain reactions to trigger other bombs.\n" +
                        "• Defeat enemies and collect power-ups.\n" +
                        "• Find the portal to progress through levels."
        );

        gameplay.setStyle(
                "-fx-font-size:15px;" +
                        "-fx-text-fill:white;" +
                        "-fx-line-spacing:7px;"
        );

        VBox content = new VBox(22, title, controls, gameplay);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setStyle(
                "-fx-background-color:#172536;" +
                        "-fx-padding:25px;"
        );

        alert.getDialogPane().setContent(content);
        alert.getDialogPane().setPrefWidth(570);
        alert.getDialogPane().setStyle(
                "-fx-background-color:#172536;"
        );

        Button okButton = (Button) alert.getDialogPane()
                .lookupButton(alert.getButtonTypes().get(0));

        okButton.setText("GOT IT");
        okButton.setStyle(
                "-fx-background-color:#087C35;" +
                        "-fx-text-fill:white;" +
                        "-fx-font-weight:bold;" +
                        "-fx-padding:8px 25px;"
        );

        alert.showAndWait();
    }
}
