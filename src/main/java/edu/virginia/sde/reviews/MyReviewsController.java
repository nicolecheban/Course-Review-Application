package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MyReviewsController {

    private int userID;

    @FXML
    private VBox reviewList;
    @FXML
    private ScrollPane reviewScrollPane;
    @FXML
    private Label messageLabel;
    @FXML
    public void initialize() {
        String username = UserSession.getInstance().getUsername();
        userID = UserSession.getInstance().getUserID(username);
        loadMyReviews(userID);
    }


    //*****************************MY REVIEWS SCENE**********************************//
    @FXML
    private void handleToCourseSearch() {
        switchToScene("/edu/virginia/sde/reviews/course-search.fxml");
    }

    public void loadMyReviews(int userID) {
        reviewList.getChildren().clear();

        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = """
            SELECT r.rating, c.subject, c.number, c.title
            FROM reviews r
            JOIN courses c ON r.courseID = c.id
            WHERE r.userID = ?
            ORDER BY r.timestamp DESC
        """;
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, userID);
            ResultSet resultSet = preparedStatement.executeQuery();

            while (resultSet.next()) {
                int rating = resultSet.getInt("rating");
                String subject = resultSet.getString("subject");
                int number = resultSet.getInt("number");
                String title = resultSet.getString("title");

                Button reviewButton = createReviewItem(rating, subject, number, title);
                reviewList.getChildren().add(reviewButton);
            }

            if (reviewList.getChildren().isEmpty()) {
                Label noReviewsLabel = new Label("You have not written any reviews yet.");
                noReviewsLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: gray;");
                reviewList.getChildren().add(noReviewsLabel);
            }
        } catch (Exception e) {
//            e.printStackTrace();
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("An error occurred while loading your reviews.");
            e.printStackTrace();
        }
    }

    private Button createReviewItem(int rating, String subject, int number, String title) {
        String courseText = subject + " " + number + ": " + title;
        String ratingText = "★".repeat(rating);

        Button reviewButton = new Button();
        reviewButton.setStyle(
                "-fx-background-color: #f9f9f9; " +
                        "-fx-padding: 10; " +
                        "-fx-border-color: lightgray; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        );
        reviewButton.setMaxWidth(Double.MAX_VALUE);

        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);

        Label leftLabel = new Label(courseText);
        leftLabel.setStyle("-fx-font-size: 14px;");

        Label rightLabel = new Label(ratingText);
        rightLabel.setStyle("-fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        hbox.getChildren().addAll(leftLabel, spacer, rightLabel);
        reviewButton.setGraphic(hbox);

        reviewButton.setOnMouseEntered(event -> reviewButton.setStyle(
                "-fx-background-color: #e3f2ff; " +
                        "-fx-padding: 10; " +
                        "-fx-border-color: lightgray; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        ));
        reviewButton.setOnMouseExited(event -> reviewButton.setStyle(
                "-fx-background-color: #f9f9f9; " +
                        "-fx-padding: 10; " +
                        "-fx-border-color: lightgray; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        ));
        reviewButton.setOnAction(event -> handleToCourseReviews(subject, number, title));

        return reviewButton;
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Stage stage = (Stage) reviewList.getScene().getWindow();
            Scene scene = new Scene(loader.load());
            stage.setScene(scene);
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("Error loading the scene.");
        }
    }
    private void handleToCourseReviews(String subject, int number, String title) {
        UserSession.getInstance().setCourseID(getCourseID(subject, number, title));

        switchToScene("/edu/virginia/sde/reviews/course-reviews.fxml");
    }
    private int getCourseID(String subject, int number, String title) {
        int courseID = -1;
        try (Connection conn = DatabaseManager.getConnection()) {
            String query = "SELECT id FROM courses WHERE subject = ? AND number = ? AND title = ?";
            PreparedStatement pstmt = conn.prepareStatement(query);
            pstmt.setString(1, subject);
            pstmt.setInt(2, number);
            pstmt.setString(3, title);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                courseID = rs.getInt("id");
            } else {
                messageLabel.setStyle("-fx-text-fill: red;");
                messageLabel.setText("Course not found.");
            }
        } catch (Exception e) {
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("An error occurred.");
            e.printStackTrace();
        }
        return courseID;
    }
}
