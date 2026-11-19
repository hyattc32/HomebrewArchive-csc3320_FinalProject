/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: Homebrew Library
 * Date: 11/14/26
 */


import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {

    public static void main(String[] args) {

        System.out.println("Testing MySQL connection...");

        try (Connection connection =
                     DatabaseConnection.getConnection()) {

            System.out.println("Successfully connected!");

            // Check which database we're connected to
            System.out.println(
                    "Database: " + connection.getCatalog()
            );

            // Check which MySQL user is connected
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                         "SELECT CURRENT_USER()")) {

                if (result.next()) {
                    System.out.println(
                            "Connected as: " + result.getString(1)
                    );
                }
            }

        } catch (SQLException e) {

            System.out.println("Connection failed!");
            System.out.println("Error: " + e.getMessage());
        }
    }
}
