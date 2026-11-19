/**
 * Name: Chloe Hyatt
 * Class: CSC3320-112
 * Final Term Project: The Homebrew Archive
 * Date: 11/14/26
 */


import java.sql.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class HomebrewDAO {

    // Retrieve all available categories
    public List<String> getAllCategories() throws SQLException {

        List<String> categories = new ArrayList<>();

        String sql = """
                SELECT category_name
                FROM Categories
                ORDER BY category_name
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                categories.add(result.getString("category_name"));
            }
        }

        return categories;
    }


    // Retrieve homebrew entries using optional search and category filters
    public List<Homebrew> searchHomebrews(String searchText,
                                          String category) throws SQLException {

        Map<Integer, Homebrew> homebrewMap = new LinkedHashMap<>();

        String sql = """
        SELECT
            h.homebrew_id,
            h.homebrew_name AS name,
            h.homebrew_description AS description,
            h.is_published,
            c.category_name,
            u.username,
            a.ability_id,
            a.ability_name AS ability_name,
            a.ability_description AS ability_description
        FROM Homebrews h
        JOIN Categories c ON h.category_id = c.category_id
        JOIN Users u ON h.creator_id = u.user_id
        LEFT JOIN Abilities a ON h.homebrew_id = a.homebrew_id
        WHERE h.homebrew_name LIKE ?
          AND (? = 'All' OR c.category_name = ?)
        ORDER BY h.homebrew_name, a.display_order, a.ability_id
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchText + "%");
            statement.setString(2, category);
            statement.setString(3, category);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {

                    int homebrewId = result.getInt("homebrew_id");

                    // Check whether this homebrew entry
                    // has already been added to the map.
                    Homebrew homebrew = homebrewMap.get(homebrewId);

                    if (homebrew == null) {

                        homebrew = new Homebrew(
                                homebrewId,
                                result.getString("name"),
                                result.getString("description"),
                                result.getString("category_name"),
                                result.getString("username"),
                                result.getBoolean("is_published")
                        );

                        homebrewMap.put(homebrewId, homebrew);
                    }

                    // Add associated abilities, if any.
                    int abilityId = result.getInt("ability_id");

                    if (!result.wasNull()) {

                        Ability ability = new Ability(
                                abilityId,
                                result.getString("ability_name"),
                                result.getString("ability_description")
                        );

                        homebrew.addAbility(ability);
                    }
                }
            }
        }

        return new ArrayList<>(homebrewMap.values());
    }
}
