package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;


public class CourseReviewsController {

    @FXML
    private TextField usernameField;
    @FXML
    private TextField passwordField;
    @FXML
    private Label messageLabel;


    //******************* LOGIN SCENE *****************************************//
    @FXML
    private void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showError("Username/password cannot be empty");
            return;
        }

        try (Connection conn = DatabaseManager.getConnection()) {
            String query = "SELECT password FROM users WHERE username = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String storedPassword = rs.getString("password");
                if (storedPassword.equals(password)) {
                    UserSession.getInstance().setUsername(username);
                    messageLabel.setStyle("-fx-text-fill: green;");
                    messageLabel.setText("Login successful!");
                    switchToScene("/edu/virginia/sde/reviews/course-search.fxml"); // Go to Course Search Scene
                    // If username is correct but password is incorrect
                } else {
                    showError("Incorrect password.");
                }
            } else {
                showError("Username not found.");
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("An error occurred.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleToSignUp() {
        switchToScene("/edu/virginia/sde/reviews/sign-up.fxml");
    }

    @FXML
    private void handleToLogin() {
        switchToScene("/edu/virginia/sde/reviews/log-in.fxml");
    }

    @FXML
    private void handleSignUp(){
        String username = usernameField.getText();
        String password = passwordField.getText();

        // Empty username and/or password field
        if (username.isEmpty() || password.isEmpty()) {
            showError("Username/password cannot be empty.");
            return;
        }
        // Password not long enough
        if (password.length() < 8) {
            showError("Password must be at least 8 character.");
            return;
        }

        try (Connection conn = DatabaseManager.getConnection()) {
            String insertSQL = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(insertSQL);
            pstmt.setString(1, username);
            pstmt.setString(2, password);

            pstmt.executeUpdate();
            messageLabel.setStyle("-fx-text-fill: green;");
            messageLabel.setText("User registered successfully!");

//            DatabaseManager.dumpDatabase();

        } catch (Exception e) {
                showError("This username is taken");
        }
    }

    @FXML
    private void handleClose(){
        // Close the application window
        Stage stage = (Stage) usernameField.getScene().getWindow();
        stage.close();
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) usernameField.getScene().getWindow();
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error loading the scene.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }

}