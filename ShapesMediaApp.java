import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import java.io.File;

public class ShapesMediaApp extends Application {
    private boolean glowEnabled = true;
    private boolean shadowEnabled = true;
    private MediaPlayer mediaPlayer;

    @Override
    public void start(Stage primaryStage) {
        Label title = new Label("JavaFX Shapes, Effects, and Media");
        title.setStyle("-fx-font-size: 22px;");

        Circle circle = new Circle(60);
        circle.setFill(Color.CORNFLOWERBLUE);
        Rectangle rectangle = new Rectangle(140, 80);
        rectangle.setFill(Color.ORANGE);
        Polygon triangle = new Polygon(0.0, 100.0, 50.0, 0.0, 100.0, 100.0);
        triangle.setFill(new LinearGradient(0, 0, 1, 1, true,
                CycleMethod.NO_CYCLE, new Stop(0, Color.MEDIUMPURPLE),
                new Stop(1, Color.DEEPPINK)));

        // apply the two effects
        Glow glow = new Glow(0.8);
        DropShadow shadow = new DropShadow(15, Color.DIMGRAY);
        circle.setEffect(glow);
        rectangle.setEffect(shadow);

        Button glowButton = new Button("Toggle Glow");
        Button shadowButton = new Button("Toggle Shadow");
        glowButton.setPrefWidth(125);
        shadowButton.setPrefWidth(125);

        // switch each effect on or off
        glowButton.setOnAction(event -> {
            glowEnabled = !glowEnabled;
            circle.setEffect(glowEnabled ? glow : null);
        });
        shadowButton.setOnAction(event -> {
            shadowEnabled = !shadowEnabled;
            rectangle.setEffect(shadowEnabled ? shadow : null);
        });

        StackPane circleArea = new StackPane(circle);
        circleArea.setMinSize(220, 220);
        StackPane rectangleArea = new StackPane(rectangle);
        rectangleArea.setMinSize(180, 220);
        StackPane triangleArea = new StackPane(triangle);
        triangleArea.setMinSize(140, 220);

        HBox shapes = new HBox(20, circleArea, rectangleArea, triangleArea);
        shapes.setAlignment(Pos.CENTER);
        HBox effects = new HBox(10, glowButton, shadowButton);
        effects.setAlignment(Pos.CENTER);

        // resize the circle when the slider moves
        Slider sizeSlider = new Slider(20, 100, 60);
        sizeSlider.setShowTickLabels(true);
        sizeSlider.setShowTickMarks(true);
        sizeSlider.setMajorTickUnit(20);
        sizeSlider.setPrefWidth(260);
        circle.radiusProperty().bind(sizeSlider.valueProperty());
        HBox sizeControls = new HBox(10, new Label("Circle Size"), sizeSlider);
        sizeControls.setAlignment(Pos.CENTER);

        Label mediaStatus = new Label("Media: sample.wav");
        Button playButton = new Button("Play");
        Button pauseButton = new Button("Pause");
        Button stopButton = new Button("Stop");
        playButton.setPrefWidth(80);
        pauseButton.setPrefWidth(80);
        stopButton.setPrefWidth(80);

        // load the local audio file and set up the media controls
        File mediaFile = new File("media/sample.wav");
        try {
            if (!mediaFile.isFile()) {
                throw new IllegalArgumentException("Audio file not found");
            }
            Media media = new Media(mediaFile.toURI().toString());
            mediaPlayer = new MediaPlayer(media);

            playButton.setOnAction(event -> mediaPlayer.play());
            pauseButton.setOnAction(event -> mediaPlayer.pause());
            stopButton.setOnAction(event -> mediaPlayer.stop());

            mediaPlayer.setOnPlaying(() -> mediaStatus.setText("Media: Playing"));
            mediaPlayer.setOnPaused(() -> mediaStatus.setText("Media: Paused"));
            mediaPlayer.setOnStopped(() -> mediaStatus.setText("Media: Stopped"));
            mediaPlayer.setOnEndOfMedia(() -> mediaStatus.setText("Media: Finished"));
            mediaPlayer.setOnError(() -> mediaStatus.setText("Unable to play audio"));
        } catch (RuntimeException e) {
            mediaStatus.setText("Unable to load media: " + e.getMessage());
            playButton.setDisable(true);
            pauseButton.setDisable(true);
            stopButton.setDisable(true);
        }

        HBox mediaControls = new HBox(10, playButton, pauseButton, stopButton);
        mediaControls.setAlignment(Pos.CENTER);
        VBox root = new VBox(15, title, shapes, effects, sizeControls,
                mediaStatus, mediaControls);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        primaryStage.setTitle("Shapes, Effects, and Media");
        primaryStage.setScene(new Scene(root, 700, 460));
        primaryStage.show();
    }

    @Override
    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.dispose();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
