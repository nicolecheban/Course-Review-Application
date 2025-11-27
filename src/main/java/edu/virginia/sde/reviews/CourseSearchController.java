package edu.virginia.sde.reviews;

import javafx.fxml.FXML;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CourseSearchController {

    @FXML
    private TextField searchField;
    @FXML
    private VBox courseList;
    @FXML
    private Label messageLabel;
    @FXML
    private void initialize() {
        refreshCourseList();
    }

    @FXML
    private void handleMyReviews() {
        switchToScene("/edu/virginia/sde/reviews/my-reviews.fxml");
    }

    @FXML
    private void handleLogOut() {
        UserSession.getInstance().setUsername(null);
        UserSession.getInstance().setCourseID(-1);
        switchToScene("/edu/virginia/sde/reviews/log-in.fxml");
    }

    @FXML
    private void handleAddCourseButton() {
        switchToScene("/edu/virginia/sde/reviews/add-course.fxml");
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase();

        if (query.isEmpty()) {
            showError("Search field cannot be empty.");
            return;
        }

        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = """
                SELECT c.subject, c.number, c.title, COALESCE(AVG(r.rating), 0) AS average_rating
                FROM courses c
                LEFT JOIN reviews r ON c.id = r.courseID
                WHERE LOWER(c.subject) LIKE ? OR CAST(c.number AS TEXT) LIKE ? OR LOWER(c.title) LIKE ?
                GROUP BY c.subject, c.number, c.title
                """;
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            String wildcardQuery = "%" + query + "%";
            preparedStatement.setString(1, wildcardQuery);
            preparedStatement.setString(2, wildcardQuery);
            preparedStatement.setString(3, wildcardQuery);

            ResultSet resultSet = preparedStatement.executeQuery();

            courseList.getChildren().clear();

            boolean hasResults = false;
            while (resultSet.next()) {
                hasResults = true;
                String subject = resultSet.getString("subject");
                int number = resultSet.getInt("number");
                String title = resultSet.getString("title");
                double avgRating = resultSet.getDouble("average_rating");

                Button courseButton = createCourseObject(subject, number, title, avgRating);

                VBox buttonContainer = new VBox(courseButton);
                buttonContainer.setSpacing(3);
                buttonContainer.setStyle("-fx-background-color: #f4f4f4;");
                buttonContainer.setMaxWidth(Double.MAX_VALUE);

                courseList.getChildren().add(buttonContainer);
            }

            if (!hasResults) {
                showError("Course not found.\nSearch by mneumonic, number, OR title.\nPress the 'Add Course' button to add a new course.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("There was an error while searching.");
        }
    }

    private void refreshCourseList() {
        try (Connection connection = DatabaseManager.getConnection()) {
            String sql = """
                SELECT c.subject, c.number, c.title, COALESCE(AVG(r.rating), 0) AS average_rating
                FROM courses c
                LEFT JOIN reviews r ON c.id = r.courseID
                GROUP BY c.subject, c.number, c.title
                """;
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            ResultSet resultSet = preparedStatement.executeQuery();

            courseList.getChildren().clear();

            while (resultSet.next()) {
                String subject = resultSet.getString("subject");
                int number = resultSet.getInt("number");
                String title = resultSet.getString("title");
                double avgRating = resultSet.getDouble("average_rating");

                Button courseButton = createCourseObject(subject, number, title, avgRating);
                courseList.getChildren().add(courseButton);
            }

            if (courseList.getChildren().isEmpty()) {
                showMessage("No courses available. Use the 'Add Course' button to add a new course.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("An error occurred while refreshing the course list.");
        }
    }

    private Button createCourseObject(String subject, int number, String title, double avgRating) {
        String buttonText = subject + " " + number + ": " + title;
        String ratingText = (avgRating == 0) ? "" : String.format("Rating: %.2f ★", avgRating);

        Button courseButton = new Button();
        courseButton.setStyle(
                "-fx-background-color: #e3f2ff; " +
                        "-fx-padding: 10; " +
                        "-fx-font-size: 14px; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        );
        courseButton.setMaxWidth(Double.MAX_VALUE);

        HBox hbox = new HBox();
        hbox.setAlignment(Pos.CENTER_LEFT);

        Label leftLabel = new Label(buttonText);
        leftLabel.setStyle("-fx-font-size: 14px;");

        Label rightLabel = new Label(ratingText);
        rightLabel.setStyle("-fx-font-size: 14px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

        hbox.getChildren().addAll(leftLabel, spacer, rightLabel);
        courseButton.setGraphic(hbox);

        courseButton.setOnMouseEntered(event -> courseButton.setStyle(
                "-fx-background-color: #f0f8ff; " +
                        "-fx-padding: 10; " +
                        "-fx-font-size: 14px; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        ));
        courseButton.setOnMouseExited(event -> courseButton.setStyle(
                "-fx-background-color: #e3f2ff; " +
                        "-fx-padding: 10; " +
                        "-fx-font-size: 14px; " +
                        "-fx-border-radius: 10px; " +
                        "-fx-background-radius: 10px;"
        ));

        courseButton.setOnAction(e -> goToCourseReviewScreen(subject, number, title));

        return courseButton;
    }

    private void populateCourseList(ResultSet rs) throws SQLException {
        courseList.getChildren().clear();

        while (rs.next()) {
            String subject = rs.getString("subject");
            int number = rs.getInt("number");
            String title = rs.getString("title");
            double avgRating = rs.getDouble("average_rating");

            String buttonText = subject + " " + number + ": " + title + "\n" +
                    (avgRating == 0 ? "" : String.format("Rating: %.2f ★", avgRating));

            Button courseButton = new Button(buttonText);
            courseButton.setStyle(
                    "-fx-background-color: #e3f2ff; " +
                            "-fx-padding: 10; " +
                            "-fx-font-size: 14px; " +
                            "-fx-border-radius: 10px; " +
                            "-fx-background-radius: 10px;"
            );
            courseButton.setMaxWidth(Double.MAX_VALUE);

            courseButton.setOnMouseEntered(event -> courseButton.setStyle(
                    "-fx-background-color: #f0f8ff; " +
                            "-fx-padding: 10; " +
                            "-fx-font-size: 14px; " +
                            "-fx-border-radius: 10px; " +
                            "-fx-background-radius: 10px;"
            ));
            courseButton.setOnMouseExited(event -> courseButton.setStyle(
                    "-fx-background-color: #e3f2ff; " +
                            "-fx-padding: 10; " +
                            "-fx-font-size: 14px; " +
                            "-fx-border-radius: 10px; " +
                            "-fx-background-radius: 10px;"
            ));

            courseButton.setOnAction(e -> {
                courseButton.setStyle(
                        "-fx-background-color: #f8fcff; " +
                                "-fx-padding: 10; " +
                                "-fx-font-size: 14px; " +
                                "-fx-border-radius: 10px; " +
                                "-fx-background-radius: 10px;"
                );
                goToCourseReviewScreen(subject, number, title);
            });

            VBox buttonContainer = new VBox(courseButton);
            buttonContainer.setSpacing(3);
            buttonContainer.setStyle("-fx-background-color: #f4f4f4;");
            buttonContainer.setMaxWidth(Double.MAX_VALUE);

            courseList.getChildren().add(buttonContainer);
        }

        courseList.setSpacing(3);

    }

    private void goToCourseReviewScreen(String subject, int number, String title) {
        UserSession.getInstance().setCourseID(getCourseID(subject, number, title));
        switchToScene("/edu/virginia/sde/reviews/course-reviews.fxml");
    }

    private void switchToScene(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Scene scene = new Scene(loader.load());
            Stage stage = (Stage) searchField.getScene().getWindow();
            stage.setScene(scene);
            stage.show();
            System.out.println("Switched to scene: " + fxmlFile);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Error loading the scene: " + fxmlFile);
        }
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
        } catch (Exception e){
            messageLabel.setStyle("-fx-text-fill: red;");
            messageLabel.setText("An error occurred.");
            e.printStackTrace();
        }
        return courseID;
    }

    private void showMessage(String message) {
        messageLabel.setText(message);
        messageLabel.setVisible(true);

        StackPane.setAlignment(messageLabel, Pos.BOTTOM_CENTER);

        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(messageLabel.opacityProperty(), 1.0)),
                new KeyFrame(Duration.seconds(7), new KeyValue(messageLabel.opacityProperty(), 0.0))
        );

        timeline.setOnFinished(event -> {
            messageLabel.setVisible(false);
            messageLabel.setOpacity(1.0);
        });

        timeline.play();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setContentText(message);
        alert.show();
    }

}
