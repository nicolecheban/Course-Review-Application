package edu.virginia.sde.reviews;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:users.db";

    public static void initializeDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL);
             Statement stmt = conn.createStatement()) {
            String createTableSQL = """
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    password TEXT NOT NULL
                );
            """;
            stmt.execute(createTableSQL);

            String createCoursesTableSQL = """
                CREATE TABLE IF NOT EXISTS courses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    subject TEXT NOT NULL,
                    number INTEGER NOT NULL,
                    title TEXT NOT NULL
                );
            """;
            stmt.execute(createCoursesTableSQL);

//            dumpDatabase();
//            String dropTableSQL = "DROP TABLE IF EXISTS reviews";
//            stmt.execute(dropTableSQL);

            String createReviewsTableSQL = """
                CREATE TABLE IF NOT EXISTS reviews (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    userID INTEGER NOT NULL,
                    courseID INTEGER NOT NULL,
                    rating INTEGER NOT NULL,
                    comment TEXT,
                    timestamp TEXT NOT NULL,
                    FOREIGN KEY (userID) REFERENCES users(id),
                    FOREIGN KEY (courseID) REFERENCES courses(id)
                );
            """;
            stmt.execute(createReviewsTableSQL);

//            dumpDatabase();

        } catch (Exception e) {}
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    public static void dumpDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT * FROM users");
            System.out.println("Users Table:");
            System.out.println("ID\tUsername\tPassword");
            System.out.println("---------------------------------------");
            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String password = rs.getString("password");
                System.out.printf("%d\t%s\t\t%s%n", id, username, password);
            }
            System.out.println("---------------------------------------");

            rs = stmt.executeQuery("SELECT * FROM courses");
            System.out.println("Courses Table:");
            System.out.println("ID\tSubject\tNumber\tTitle");
            System.out.println("---------------------------------------------------");
            while (rs.next()) {
                int id = rs.getInt("id");
                String subject = rs.getString("subject");
                int number = rs.getInt("number");
                String title = rs.getString("title");
                System.out.printf("%d\t%s\t%d\t%s%n", id, subject, number, title);
            }
            System.out.println("---------------------------------------------------");

            rs = stmt.executeQuery("SELECT * FROM reviews");
            System.out.println("Reviews Table:");
            System.out.println("ID\tUserID\tCourseID\tRating\tComment\tTimestamp");
            System.out.println("--------------------------------------------------------");
            while (rs.next()) {
                int id = rs.getInt("id");
                int userID = rs.getInt("userID");
                int courseID = rs.getInt("courseID");
                int rating = rs.getInt("rating");
                String comment = rs.getString("comment");
                String timestamp = rs.getString("timestamp");
                System.out.printf("%d\t%d\t%d\t%d\t%s\t%s%n", id, userID, courseID, rating, comment, timestamp);
            }
            System.out.println("--------------------------------------------------------");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
