package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;


public class EditReviewsController {

    private int userID;
    private int courseID;

    @FXML
    private Label courseNameLabel;
    @FXML
    private ChoiceBox<Integer> ratingChoiceBox;
    @FXML
    private TextArea commentsTextArea;
    @FXML
    private Label messageLabel;
    @FXML
    public void initialize() {
        String username = UserSession.getInstance().getUsername();
        userID = UserSession.getInstance().getUserID(username);
        courseID = UserSession.getInstance().getCourseID();
        loadCurrentRating(userID, courseID);
    }

    //*************************EDIT REVIEW SCENE**********************************//
    private void loadCurrentRating(int userID, int courseID) {
        ratingChoiceBox.getItems().clear();
        ratingChoiceBox.getItems().addAll(1, 2, 3, 4, 5);

        try (Connection connection = DatabaseManager.getConnection()) {
            // Load course details
            String courseSql = "SELECT subject, number, title FROM courses WHERE id = ?";
            PreparedStatement courseStatement = connection.prepareStatement(courseSql);
            courseStatement.setInt(1, courseID);
            ResultSet courseResultSet = courseStatement.executeQuery();

            if (courseResultSet.next()) {
                String subject = courseResultSet.getString("subject");
                int number = courseResultSet.getInt("number");
                String title = courseResultSet.getString("title");
                courseNameLabel.setText(String.format("%s %d: %s", subject, number, title));
            }

            // Load user's current review
            String sql = """ 
                SELECT r.rating, r.comment, r.timestamp 
                FROM reviews r 
                WHERE r.courseID = ? AND r.userID = ? 
                """;
            PreparedStatement myReviewStatement = connection.prepareStatement(sql);
            myReviewStatement.setInt(1, courseID);
            myReviewStatement.setInt(2, userID);
            ResultSet rs = myReviewStatement.executeQuery();

            if (rs.next()) {
                int myRating = rs.getInt("rating");
                String myComment = rs.getString("comment");
                ratingChoiceBox.setValue(myRating);
                commentsTextArea.setText(myComment);
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error fetching your review for selected course.");
            e.printStackTrace();
        }
    }

    @FXML
    private void handleBackToCourseReviewsButton() {
        switchToScene("/edu/virginia/sde/reviews/course-reviews.fxml");
    }

    @FXML
    private void handleSubmitReviewButton() {
        Integer rating = ratingChoiceBox.getValue();
        String comment = commentsTextArea.getText();
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        SimpleDateFormat dateFormat = new SimpleDateFormat("MM/dd/yyyy HH:mm");
        String timestampString = dateFormat.format(timestamp);

        if (rating == null) {
            showError("Please select a rating.");
            return;
        }

        try (Connection connection = DatabaseManager.getConnection()) {
            // Delete user's current review for this course if it exists
            String deleteReviewQuery = "DELETE FROM reviews WHERE userID = ? AND courseID = ?";
            PreparedStatement deleteReviewStmt = connection.prepareStatement(deleteReviewQuery);
            deleteReviewStmt.setInt(1, userID);
            deleteReviewStmt.setInt(2, courseID);
            deleteReviewStmt.executeUpdate();

            // INSERT the new review
            String insertReviewQuery = "INSERT INTO reviews (userID, courseID, rating, comment, timestamp) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement insertReviewStmt = connection.prepareStatement(insertReviewQuery);
            insertReviewStmt.setInt(1, userID);
            insertReviewStmt.setInt(2, courseID);
            insertReviewStmt.setFloat(3, rating);
            insertReviewStmt.setString(4, comment);
            insertReviewStmt.setString(5, timestampString);
            insertReviewStmt.executeUpdate();
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error submitting your review.");
            e.printStackTrace();
        }

        // Return to Course Reviews scene
        switchToScene("/edu/virginia/sde/reviews/course-reviews.fxml");
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) ratingChoiceBox.getScene().getWindow();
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
