package backend;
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

import frontend.AddHomebrewDialog;

public class HomebrewDAO {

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


    public List<Homebrew> searchHomebrews(String searchText, String category, int currentUserID) throws SQLException {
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
          AND (h.is_published = TRUE OR h.creator_id = ?)
        ORDER BY h.homebrew_name, a.display_order, a.ability_id
        """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + searchText + "%");
            statement.setString(2, category);
            statement.setString(3, category);
            statement.setInt(4, currentUserID);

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


    public int addHomebrew(
            int creatorId,
            String name,
            String description,
            String categoryName,
            List<AddHomebrewDialog.AbilityInput> abilities,
            boolean published
    ) throws SQLException {

        String categorySql = """
                SELECT category_id
                FROM Categories
                WHERE category_name = ?
                """;

        String homebrewSql = """
                INSERT INTO Homebrews
                    (creator_id, category_id, homebrew_name,
                    homebrew_description, is_published)
                VALUES (?, ?, ?, ?, ?)
                """;

        String abilitySql = """
                INSERT INTO Abilities
                    (homebrew_id, ability_name, ability_description,
                    display_order)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            connection.setAutoCommit(false);

            try {

                int categoryId;

                try (PreparedStatement categoryStatement =
                            connection.prepareStatement(categorySql)) {

                    categoryStatement.setString(1, categoryName);

                    try (ResultSet result = categoryStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Could not find category: " + categoryName
                            );
                        }

                        categoryId = result.getInt("category_id");
                    }
                }


                // 2. Insert the homebrew entry.
                int homebrewId;

                try (PreparedStatement homebrewStatement =
                            connection.prepareStatement(
                                    homebrewSql,
                                    Statement.RETURN_GENERATED_KEYS
                            )) {

                    homebrewStatement.setInt(1, creatorId);
                    homebrewStatement.setInt(2, categoryId);
                    homebrewStatement.setString(3, name);
                    homebrewStatement.setString(4, description);
                    homebrewStatement.setBoolean(5, published);

                    homebrewStatement.executeUpdate();

                    try (ResultSet keys = homebrewStatement.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException("Creating the homebrew did not return an ID.");
                        }

                        homebrewId = keys.getInt(1);
                    }
                }


                if (abilities != null && !abilities.isEmpty()) {

                    try (PreparedStatement abilityStatement = connection.prepareStatement(abilitySql)) {

                        int displayOrder = 1;

                        for (AddHomebrewDialog.AbilityInput ability : abilities) {

                            abilityStatement.setInt(1, homebrewId);
                            abilityStatement.setString(2, ability.getName());
                            abilityStatement.setString(3, ability.getDescription());
                            abilityStatement.setInt(4, displayOrder);

                            abilityStatement.executeUpdate();

                            displayOrder++;
                        }
                    }
                }

                connection.commit();

                return homebrewId;

            } catch (SQLException e) {
                connection.rollback();

                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }


    // Update an existing homebrew entry and its abilities.
    public void updateHomebrew(
            int homebrewId,
            int creatorId,
            String name,
            String description,
            String categoryName,
            List<AddHomebrewDialog.AbilityInput> abilities,
            boolean published
    ) throws SQLException {

        String categorySql = """
                SELECT category_id
                FROM Categories
                WHERE category_name = ?
                """;

        String homebrewSql = """
                UPDATE Homebrews
                SET category_id = ?,
                    homebrew_name = ?,
                    homebrew_description = ?,
                    is_published = ?
                WHERE homebrew_id = ?
                  AND creator_id = ?
                """;

        String deleteAbilitiesSql = """
                DELETE FROM Abilities
                WHERE homebrew_id = ?
                """;

        String insertAbilitySql = """
                INSERT INTO Abilities
                    (homebrew_id, ability_name,
                    ability_description, display_order)
                VALUES (?, ?, ?, ?)
                """;

        String ownershipSql = """
                SELECT homebrew_id
                FROM Homebrews
                WHERE homebrew_id = ?
                AND creator_id = ?
                FOR UPDATE
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            connection.setAutoCommit(false);

            try {
                int categoryId;

                try (PreparedStatement categoryStatement =
                             connection.prepareStatement(categorySql)) {

                    categoryStatement.setString(1, categoryName);

                    try (ResultSet result = categoryStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new SQLException(
                                    "Could not find category: " + categoryName
                            );
                        }

                        categoryId = result.getInt("category_id");
                    }
                }

                // Verify ownership before making any changes.
                try (PreparedStatement ownershipStatement = connection.prepareStatement(ownershipSql)) {
                    
                    ownershipStatement.setInt(1, homebrewId);
                    ownershipStatement.setInt(2, creatorId);

                    try (ResultSet result = ownershipStatement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Homebrew could not be found or you do not own it.");
                        }
                    }
                }

                try (PreparedStatement homebrewStatement =
                             connection.prepareStatement(homebrewSql)) {

                    homebrewStatement.setInt(1, categoryId);
                    homebrewStatement.setString(2, name);
                    homebrewStatement.setString(3, description);
                    homebrewStatement.setBoolean(4, published);
                    homebrewStatement.setInt(5, homebrewId);
                    homebrewStatement.setInt(6, creatorId);
                    

                    homebrewStatement.executeUpdate();
                }

                try (PreparedStatement deleteStatement =
                             connection.prepareStatement(deleteAbilitiesSql)) {

                    deleteStatement.setInt(1, homebrewId);

                    deleteStatement.executeUpdate();
                }

                if (abilities != null && !abilities.isEmpty()) {

                    try (PreparedStatement abilityStatement =
                                 connection.prepareStatement(insertAbilitySql)) {

                        int displayOrder = 1;

                        for (AddHomebrewDialog.AbilityInput ability : abilities) {

                            abilityStatement.setInt(1, homebrewId);
                            abilityStatement.setString(2, ability.getName());
                            abilityStatement.setString(3, ability.getDescription());
                            abilityStatement.setInt(4, displayOrder);

                            abilityStatement.executeUpdate();

                            displayOrder++;
                        }
                    }
                }

                connection.commit();

            } catch (SQLException e) {
                connection.rollback();
                throw e;

            } finally {
                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }


    public boolean deleteHomebrew(int homebrewId, int creatorId)
            throws SQLException {

        String ownershipSql = """
                SELECT homebrew_id
                FROM Homebrews
                WHERE homebrew_id = ?
                  AND creator_id = ?
                FOR UPDATE
                """;

        String deleteAbilitiesSql = """
                DELETE FROM Abilities
                WHERE homebrew_id = ?
                """;

        String deleteFavoritesSql = """
                DELETE FROM SavedHomebrews
                WHERE homebrew_id = ?
                """;

        String deleteHomebrewSql = """
                DELETE FROM Homebrews
                WHERE homebrew_id = ?
                  AND creator_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            boolean originalAutoCommit = connection.getAutoCommit();

            connection.setAutoCommit(false);

            try {

                try (PreparedStatement ownershipStatement =
                             connection.prepareStatement(ownershipSql)) {

                    ownershipStatement.setInt(1, homebrewId);
                    ownershipStatement.setInt(2, creatorId);

                    try (ResultSet result = ownershipStatement.executeQuery()) {

                        if (!result.next()) {
                            connection.rollback();
                            return false;
                        }
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteAbilitiesSql)) {

                    statement.setInt(1, homebrewId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteFavoritesSql)) {

                    statement.setInt(1, homebrewId);
                    statement.executeUpdate();
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(deleteHomebrewSql)) {

                    statement.setInt(1, homebrewId);
                    statement.setInt(2, creatorId);

                    int rowsDeleted = statement.executeUpdate();

                    if (rowsDeleted != 1) {
                        throw new SQLException(
                                "The homebrew could not be deleted."
                        );
                    }
                }

                connection.commit();

                return true;

            } catch (SQLException e) {

                connection.rollback();
                throw e;

            } finally {

                connection.setAutoCommit(originalAutoCommit);
            }
        }
    }

}
