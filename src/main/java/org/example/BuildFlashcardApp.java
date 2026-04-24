package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class BuildFlashcardApp extends Application {

    private List<String[]> cards = new ArrayList<>();
    private int currentIndex = 0;
    private boolean isQuestionSide = true;

    private Label indexLabel;
    private Label cardLabel;

    @Override
    public void start(Stage primaryStage) {
        loadCards();

        if (cards.isEmpty()) {
            Label errorLabel = new Label("No cards found. Add cards to cards.txt and restart.");
            VBox errorLayout = new VBox(errorLabel);
            errorLayout.setAlignment(Pos.CENTER);
            Scene errorScene = new Scene(errorLayout, 480, 300);
            primaryStage.setScene(errorScene);
            primaryStage.setTitle("Flashcard App");
            primaryStage.show();
            return;
        }

        indexLabel = new Label();
        
        cardLabel = new Label();
        cardLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        cardLabel.setWrapText(true);
        cardLabel.setTextAlignment(TextAlignment.CENTER);
        cardLabel.setAlignment(Pos.CENTER);
        cardLabel.setMinSize(400, 150);
        cardLabel.setPadding(new Insets(20));

        Button prevButton = new Button("Previous");
        Button flipButton = new Button("Flip");
        Button nextButton = new Button("Next");

        HBox buttonBox = new HBox(20, prevButton, flipButton, nextButton);
        buttonBox.setAlignment(Pos.CENTER);

        VBox root = new VBox(16);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.getChildren().addAll(indexLabel, cardLabel, buttonBox);

        prevButton.setOnAction(e -> {
            currentIndex--;
            if (currentIndex < 0) {
                currentIndex = cards.size() - 1;
            }
            isQuestionSide = true;
            updateView();
        });

        nextButton.setOnAction(e -> {
            currentIndex++;
            if (currentIndex >= cards.size()) {
                currentIndex = 0;
            }
            isQuestionSide = true;
            updateView();
        });

        flipButton.setOnAction(e -> {
            isQuestionSide = !isQuestionSide;
            updateView();
        });

        updateView();

        Scene scene = new Scene(root, 480, 300);
        primaryStage.setTitle("Flashcard App");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void loadCards() {
        File file = new File("cards.txt");
        if (!file.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length >= 2) {
                    cards.add(new String[]{parts[0].trim(), parts[1].trim()});
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void updateView() {
        indexLabel.setText("Card " + (currentIndex + 1) + " / " + cards.size());
        
        String[] currentCard = cards.get(currentIndex);
        if (isQuestionSide) {
            cardLabel.setText(currentCard[0]);
            cardLabel.setStyle("-fx-background-color: lightblue;");
        } else {
            cardLabel.setText(currentCard[1]);
            cardLabel.setStyle("-fx-background-color: lightgreen;");
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
