package org.example;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class BuildContactBook extends Application {

    private Stage stage;
    private Scene scene1;
    private Scene scene2;

    private ListView<String> contactListView;
    private Label errorLabelScene1;
    private Label errorLabelScene2;

    private List<String> rawLines = new ArrayList<>();
    private final String FILE_NAME = "contacts.txt";

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // ==================== SCENE 1 ====================
        contactListView = new ListView<>();
        Button addNewButton = new Button("Add New");
        Button deleteButton = new Button("Delete Selected");
        Button refreshButton = new Button("Refresh");
        
        errorLabelScene1 = new Label();
        errorLabelScene1.setTextFill(Color.RED);

        HBox buttonsBox1 = new HBox(10, addNewButton, deleteButton, refreshButton);
        buttonsBox1.setAlignment(Pos.CENTER);

        VBox layout1 = new VBox(15, new Label("Contacts:"), contactListView, buttonsBox1, errorLabelScene1);
        layout1.setPadding(new Insets(20));
        scene1 = new Scene(layout1, 480, 380);

        // Events Scene 1
        addNewButton.setOnAction(e -> {
            errorLabelScene2.setText("");
            stage.setScene(scene2);
        });

        refreshButton.setOnAction(e -> loadContacts());

        deleteButton.setOnAction(e -> {
            int selectedIndex = contactListView.getSelectionModel().getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < rawLines.size()) {
                rawLines.remove(selectedIndex);
                rewriteFile();
                loadContacts();
            } else {
                errorLabelScene1.setText("Please select a contact to delete.");
            }
        });

        // ==================== SCENE 2 ====================
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        TextField nameField = new TextField();
        TextField phoneField = new TextField();
        TextField emailField = new TextField();

        grid.add(new Label("Name:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Phone:"), 0, 1);
        grid.add(phoneField, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(emailField, 1, 2);

        Button saveButton = new Button("Save");
        Button cancelButton = new Button("Cancel");
        
        errorLabelScene2 = new Label();
        errorLabelScene2.setTextFill(Color.RED);

        HBox buttonsBox2 = new HBox(10, saveButton, cancelButton);
        buttonsBox2.setAlignment(Pos.CENTER);

        VBox layout2 = new VBox(20, new Label("Add New Contact"), grid, buttonsBox2, errorLabelScene2);
        layout2.setAlignment(Pos.CENTER);
        layout2.setPadding(new Insets(20));
        scene2 = new Scene(layout2, 480, 380);

        // Events Scene 2
        saveButton.setOnAction(e -> {
            String name = nameField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();

            if (name.isEmpty() || phone.isEmpty() || email.isEmpty()) {
                errorLabelScene2.setText("All fields are required.");
                return;
            }

            try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, true))) {
                bw.write(name + "|" + phone + "|" + email);
                bw.newLine();
                
                nameField.clear();
                phoneField.clear();
                emailField.clear();
                
                loadContacts();
                stage.setScene(scene1);
            } catch (IOException ex) {
                errorLabelScene2.setText("Error saving contact: " + ex.getMessage());
            }
        });

        cancelButton.setOnAction(e -> {
            nameField.clear();
            phoneField.clear();
            emailField.clear();
            errorLabelScene1.setText("");
            stage.setScene(scene1);
        });

        // ==================== INIT ====================
        loadContacts();
        primaryStage.setTitle("Mini Contact Book");
        primaryStage.setScene(scene1);
        primaryStage.show();
    }

    private void loadContacts() {
        contactListView.getItems().clear();
        rawLines.clear();
        errorLabelScene1.setText("");

        File file = new File(FILE_NAME);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue; // Skip empty lines
                
                rawLines.add(line);
                String[] parts = line.split("\\|");
                if (parts.length >= 3) {
                    contactListView.getItems().add(parts[0] + " - " + parts[1] + "@" + parts[2]);
                } else {
                    contactListView.getItems().add(line); // Fallback for malformed lines
                }
            }
        } catch (IOException ex) {
            errorLabelScene1.setText("Error loading contacts: " + ex.getMessage());
        }
    }

    private void rewriteFile() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME, false))) {
            for (String line : rawLines) {
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException ex) {
            errorLabelScene1.setText("Error rewriting file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
