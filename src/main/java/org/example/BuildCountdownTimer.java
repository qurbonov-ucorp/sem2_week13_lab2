package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Duration;

public class BuildCountdownTimer extends Application {

    private int remainingSeconds = 0;
    private Timeline timeline;
    private FadeTransition fadeTransition;
    private Label timeLabel;
    private Label errorLabel;

    @Override
    public void start(Stage primaryStage) {
        TextField minutesField = new TextField();
        minutesField.setPromptText("Minutes");
        minutesField.setMaxWidth(80);

        errorLabel = new Label();
        errorLabel.setTextFill(Color.RED);

        timeLabel = new Label("00:00");
        timeLabel.setFont(Font.font("Monospaced", FontWeight.BOLD, 52));
        
        Button startButton = new Button("Start");
        Button pauseResumeButton = new Button("Pause/Resume");
        Button resetButton = new Button("Reset");

        HBox topBox = new HBox(10, new Label("Minutes:"), minutesField, startButton);
        topBox.setAlignment(Pos.CENTER);

        HBox buttonBox = new HBox(10, pauseResumeButton, resetButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(topBox, errorLabel, timeLabel, buttonBox);

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            remainingSeconds--;
            updateDisplay();

            if (remainingSeconds <= 0) {
                timeline.stop();
                triggerAlarm();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);

        fadeTransition = new FadeTransition(Duration.seconds(0.5), timeLabel);
        fadeTransition.setFromValue(1.0);
        fadeTransition.setToValue(0.1);
        fadeTransition.setAutoReverse(true);
        fadeTransition.setCycleCount(Animation.INDEFINITE);

        startButton.setOnAction(e -> {
            String text = minutesField.getText().trim();
            try {
                int minutes = Integer.parseInt(text);
                if (minutes <= 0) {
                    errorLabel.setText("Enter a positive number.");
                    return;
                }
                
                errorLabel.setText("");
                remainingSeconds = minutes * 60;
                
                resetStyle();
                updateDisplay();
                
                timeline.playFromStart();
                
            } catch (NumberFormatException ex) {
                errorLabel.setText("Invalid number.");
            }
        });

        pauseResumeButton.setOnAction(e -> {
            if (timeline != null && remainingSeconds > 0) {
                if (timeline.getStatus() == Animation.Status.RUNNING) {
                    timeline.pause();
                } else if (timeline.getStatus() == Animation.Status.PAUSED) {
                    timeline.play();
                }
            }
        });

        resetButton.setOnAction(e -> {
            if (timeline != null) {
                timeline.stop();
            }
            remainingSeconds = 0;
            resetStyle();
            updateDisplay();
            errorLabel.setText("");
            minutesField.clear();
        });

        Scene scene = new Scene(root, 340, 260);
        primaryStage.setTitle("Countdown Timer");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void updateDisplay() {
        int minutes = remainingSeconds / 60;
        int seconds = remainingSeconds % 60;
        timeLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void resetStyle() {
        if (fadeTransition != null) {
            fadeTransition.stop();
        }
        timeLabel.setOpacity(1.0);
        timeLabel.setTextFill(Color.BLACK);
    }

    private void triggerAlarm() {
        timeLabel.setTextFill(Color.RED);
        fadeTransition.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
