package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewReviewsController {

    private int userID;
    private int courseID;

    @FXML
    private Label courseNameLabel;
    @FXML
    private Label courseRatingLabel;
    @FXML
    private VBox courseReviewsList;
    @FXML
    private Label myRatingLabel;
    @FXML
    private Label myTimestampLabel;
    @FXML
    private Label myCommentsLabel;
    @FXML
    private Label messageLabel;
    @FXML
    public void initialize() {
        String username = UserSession.getInstance().getUsername();
        userID = UserSession.getInstance().getUserID(username);
        courseID = UserSession.getInstance().getCourseID();
        loadCourseDetails(courseID);
        loadCourseReviews(courseID);
        loadMyCourseReview(userID, courseID);
    }

    //*************************COURSE REVIEWS SCENE**********************************//
    private void loadCourseDetails(int courseID) {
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

            // Load course's average rating
            String ratingSql = "SELECT COALESCE(AVG(rating), 0) AS average_rating FROM reviews WHERE courseID = ?";
            PreparedStatement ratingStatement = connection.prepareStatement(ratingSql);
            ratingStatement.setInt(1, courseID);
            ResultSet ratingResultSet = ratingStatement.executeQuery();

            if (ratingResultSet.next()) {
                double averageRating = ratingResultSet.getDouble("average_rating");
                if (averageRating != 0) {
                    courseRatingLabel.setText(String.format("Rating: %.2f", averageRating));
                } else {
                    courseRatingLabel.setText("Rating: -");
                }
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error fetching data for selected course.");
            e.printStackTrace();
        }
    }

    private void loadCourseReviews(int courseID) {
        try (Connection connection = DatabaseManager.getConnection()) {
            // Load reviews
            String sql = "SELECT rating, comment, timestamp FROM reviews WHERE courseID = ? ORDER BY timestamp DESC";
            PreparedStatement reviewStatement = connection.prepareStatement(sql);
            reviewStatement.setInt(1, courseID);
            ResultSet reviewResultSet = reviewStatement.executeQuery();
            courseReviewsList.getChildren().clear();
            while (reviewResultSet.next()) {
                int rating = reviewResultSet.getInt("rating");
                String comment = reviewResultSet.getString("comment");
                String timestamp = reviewResultSet.getString("timestamp");
                HBox reviewHBox = createReviewItem(rating, comment, timestamp);
                courseReviewsList.getChildren().add(reviewHBox);
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error fetching reviews for selected course.");
            e.printStackTrace();
        }
    }

    private void loadMyCourseReview(int userID, int courseID) {
        try (Connection connection = DatabaseManager.getConnection()) {
            // Load user's review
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
                String myTimestamp = rs.getString("timestamp");
                myRatingLabel.setText(String.valueOf(myRating));
                myCommentsLabel.setText(myComment);
                myTimestampLabel.setText(myTimestamp);
            } else {
                myRatingLabel.setText("");
                myCommentsLabel.setText("Add a review by clicking Add/Edit above");
                myTimestampLabel.setText("");
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error fetching your review for selected course.");
            e.printStackTrace();
        }
    }

    private HBox createReviewItem(int rating, String comment, String timestamp) {
        HBox reviewHBox = new HBox();
        reviewHBox.setPrefHeight(58.0);
        reviewHBox.setPrefWidth(517.0);
        reviewHBox.setSpacing(10);
        reviewHBox.setStyle("-fx-padding: 10; -fx-border-color: lightgray; -fx-background-color: #f9f9f9;");

        VBox ratingTimestampVBox = new VBox();
        ratingTimestampVBox.setPrefHeight(58.0);
        ratingTimestampVBox.setPrefWidth(101.0);
        ratingTimestampVBox.setSpacing(5);

        Label ratingLabel = new Label(String.valueOf(rating));
        ratingLabel.setTextFill(javafx.scene.paint.Color.web("#6e6d6d"));
        ratingLabel.setFont(new Font("System", 20.0));
        VBox.setMargin(ratingLabel, new Insets(8.0, 0, 0, 45.0));

        Label timestampLabel = new Label(timestamp);
        timestampLabel.setTextFill(javafx.scene.paint.Color.web("#6e6d6d"));
        timestampLabel.setPrefHeight(23.0);
        timestampLabel.setPrefWidth(101.0);
        VBox.setMargin(timestampLabel, new Insets(0, 0, 0, 5.0));

        ratingTimestampVBox.getChildren().addAll(ratingLabel, timestampLabel);

        Label commentLabel = new Label(comment);
        commentLabel.setTextFill(javafx.scene.paint.Color.web("#6e6d6d"));
        commentLabel.setPrefHeight(69.0);
        commentLabel.setPrefWidth(347.0);
        commentLabel.setWrapText(true);
        HBox.setMargin(commentLabel, new Insets(0, 0, 0, 10.0));

        reviewHBox.getChildren().addAll(ratingTimestampVBox, commentLabel);

        return reviewHBox;
    }


    @FXML
    private void handleBackToCourseSearchButton() {
        switchToScene("/edu/virginia/sde/reviews/course-search.fxml");
    }

    @FXML
    private void handleAddOrEditMyReviewButton() {
        switchToScene("/edu/virginia/sde/reviews/edit-review.fxml");
    }

    @FXML
    private void handleDeleteMyReviewButton() {
        try (Connection conn = DatabaseManager.getConnection()) {
            String sql = "DELETE FROM reviews WHERE userID = ? AND courseID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userID);
            stmt.setInt(2, courseID);
            int rowsChanged = stmt.executeUpdate();

            if (rowsChanged > 0) {
                // Remove review from screen
                myRatingLabel.setText("");
                myCommentsLabel.setText("Add a review by clicking Add/Edit above");
                myTimestampLabel.setText("");
                loadCourseDetails(courseID);
                loadCourseReviews(courseID);
            } else {
                showError("You haven't submitted a review yet\nAdd a review by clicking Add/Edit");
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("An error occurred while deleting your review.");
            e.printStackTrace();
        }
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) courseNameLabel.getScene().getWindow();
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
