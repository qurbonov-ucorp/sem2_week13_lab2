package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;

public class BuildExpenseTracker extends Application {

    private static final String FILE_NAME = "expenses.txt";

    @Override
    public void start(Stage primaryStage) {
        // 1. GridPane form
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(12);
        gridPane.setPadding(new Insets(20));

        Label categoryLabel = new Label("Category:");
        TextField categoryField = new TextField();
        
        Label amountLabel = new Label("Amount:");
        TextField amountField = new TextField();
        
        Label noteLabel = new Label("Note:");
        TextField noteField = new TextField();

        gridPane.add(categoryLabel, 0, 0);
        gridPane.add(categoryField, 1, 0);
        gridPane.add(amountLabel, 0, 1);
        gridPane.add(amountField, 1, 1);
        gridPane.add(noteLabel, 0, 2);
        gridPane.add(noteField, 1, 2);

        // Buttons and Status Label
        Button addButton = new Button("Add Expense");
        Button showSummaryButton = new Button("Show Summary");
        Button clearButton = new Button("Clear Fields");
        
        Label statusLabel = new Label();

        // Summary Area
        TextArea summaryArea = new TextArea();
        summaryArea.setEditable(false);

        // 2. Add Expense button
        addButton.setOnAction(e -> {
            String category = categoryField.getText().trim();
            String amountStr = amountField.getText().trim();
            String note = noteField.getText().trim();

            if (category.isEmpty() || amountStr.isEmpty()) {
                statusLabel.setText("Error: Category and Amount cannot be empty.");
                statusLabel.setTextFill(Color.RED);
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                
                try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                    writer.write(category + "|" + amount + "|" + note);
                    writer.newLine();
                    
                    statusLabel.setText("Saved!");
                    statusLabel.setTextFill(Color.GREEN);
                } catch (IOException ex) {
                    statusLabel.setText("Error saving to file.");
                    statusLabel.setTextFill(Color.RED);
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("Error: Amount must be a valid number.");
                statusLabel.setTextFill(Color.RED);
            }
        });

        // 3. Show Summary button
        showSummaryButton.setOnAction(e -> {
            summaryArea.clear();
            double totalAmount = 0.0;
            
            File file = new File(FILE_NAME);
            if (!file.exists()) {
                summaryArea.setText("No expenses found.");
                return;
            }

            try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 2) {
                        String category = parts[0];
                        double amount = Double.parseDouble(parts[1]);
                        String note = parts.length > 2 ? parts[2] : "";
                        
                        totalAmount += amount;
                        
                        String displayLine = category + " - $" + String.format("%.2f", amount);
                        if (!note.isEmpty()) {
                            displayLine += " (" + note + ")";
                        }
                        summaryArea.appendText(displayLine + "\n");
                    }
                }
                summaryArea.appendText(String.format("Total: $%.2f\n", totalAmount));
            } catch (IOException | NumberFormatException ex) {
                summaryArea.appendText("Error reading file.\n");
            }
        });

        // 4. Clear Fields button
        clearButton.setOnAction(e -> {
            categoryField.clear();
            amountField.clear();
            noteField.clear();
            statusLabel.setText("");
        });

        HBox buttonBox = new HBox(10, addButton, showSummaryButton, clearButton);

        // 5. Arrange in VBox
        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(gridPane, buttonBox, statusLabel, summaryArea);

        Scene scene = new Scene(root, 460, 420);
        primaryStage.setTitle("Expense Tracker");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
