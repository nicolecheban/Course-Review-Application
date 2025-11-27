# Course Review Application

## Project Overview
The Course Review Application is a JavaFX-based desktop application designed to help students share and discover course experiences. It allows users to:
*   **Create Accounts & Log In**: Secure user authentication with username and password.
*   **Search Courses**: Find courses by subject mnemonic, number, or title.
*   **Add Courses**: Contribute to the database by adding new courses.
*   **Write & Edit Reviews**: Rate courses (1-5 stars) and write detailed comments.
*   **Manage Reviews**: View and delete your own past reviews.

The application uses a SQLite database (`users.db`) to store all data persistently.

## How to Run

**Prerequisites**:
*   Java JDK 17 or higher (Project uses Java 21 features)
*   Gradle (Wrapper included)

**Steps**:
1.  Open a terminal or command prompt.
2.  Navigate to the project root directory.
3.  Build the project:
    ```bash
    ./gradlew build
    ```
    *(On Windows, use `gradlew build`)*
4.  Run the application:
    ```bash
    ./gradlew run
    ```
    *(On Windows, use `gradlew run`)*

## Specific Contributions

*   **Login Scene**: Implemented the complete UI and functionality for user authentication (`log-in.fxml`, `CourseReviewsController`).
*   **Sign Up Scene**: Implemented the complete UI and functionality for new user registration (`sign-up.fxml`, `CourseReviewsController`).
*   **My Reviews Scene**: Implemented the UI and functionality for users to view their submission history (`my-reviews.fxml`, `MyReviewsController`).


