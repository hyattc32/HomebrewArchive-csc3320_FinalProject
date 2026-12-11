package backend;
/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public List<User> getAllUsers() throws SQLException {

        List<User> users = new ArrayList<>();

        String sql = """
                SELECT user_id, username, email
                FROM Users
                ORDER BY username
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                User user = new User(
                        result.getInt("user_id"),
                        result.getString("username"),
                        result.getString("email")
                );

                users.add(user);
            }
        }

        return users;
    }


    public User createUser(String username) throws SQLException {

        String sql = """
                INSERT INTO Users (username)
                VALUES (?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, username);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {

                    int userId = keys.getInt(1);

                    return new User(userId, username, null);
                }
            }
        }

        throw new SQLException("Creating the user failed. No user ID was returned.");
    }
}
