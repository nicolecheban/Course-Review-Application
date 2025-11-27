package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddCourseController {

    @FXML
    private TextField subjectField;
    @FXML
    private TextField numberField;
    @FXML
    private TextField titleField;

    @FXML
    private void handleAddCourse() {
        String subject = subjectField.getText().toUpperCase();
        String title = titleField.getText();
        int courseNumber;

        try {
            courseNumber = Integer.parseInt(numberField.getText())
;        } catch (NumberFormatException e) {
            showError("Course number must be a 4 digit number");
            return;
        }

        if (!(courseNumber >= 1000 && courseNumber <= 9999)) {
            showError("Course number must be a 4 digit number");
            return;
        }

        if (!subject.matches("[A-Za-z]{2,4}")) {
            showError("Mnemonic must be 2-4 letters.");
            return;
        }

        if (title.isEmpty() || title.length() > 50) {
            showError("Title must be 1-50 characters long");
            return;
        }

        try (Connection conn = DatabaseManager.getConnection()) {
            String checkSQL = "SELECT id FROM courses WHERE subject = ? AND number = ? AND title = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSQL);
            checkStmt.setString(1, subject);
            checkStmt.setInt(2, courseNumber);
            checkStmt.setString(3, title);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next()) {
                showError("The course you're trying to add already exists");
            } else {
                String sql = "INSERT INTO courses (subject, number, title) VALUES (?, ?, ?)";
                PreparedStatement preparedStatement = conn.prepareStatement(sql);
                preparedStatement.setString(1, subject);
                preparedStatement.setInt(2, courseNumber);
                preparedStatement.setString(3, title);

                int rowsAffected = preparedStatement.executeUpdate();

                if (rowsAffected > 0) {
                    switchToScene("/edu/virginia/sde/reviews/course-search.fxml");
                } else {
                    showError("Failed to add the course.");
                }
            }

        } catch (Exception e) {
            showError("An error occurred while adding the course.");

        }
    }

    @FXML
    private void handleBack() {
        switchToScene("/edu/virginia/sde/reviews/course-search.fxml");
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) subjectField.getScene().getWindow();
            stage.setScene(new Scene(loader.load()));
        } catch (Exception e) {
            showError("Error loading the scene.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }
}
