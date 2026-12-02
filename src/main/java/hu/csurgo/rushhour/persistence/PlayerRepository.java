package hu.csurgo.rushhour.persistence;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PlayerRepository {
    private final DatabaseManager databaseManager;

    public PlayerRepository(DatabaseManager databaseManager) {
        if(databaseManager == null) {
            throw new IllegalArgumentException("A DatabaseManager nem lehet üres");
        }

        this.databaseManager = databaseManager;
    }

    public void addPlayer(String name) throws SQLException {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres");
        }

        String sql = "INSERT INTO players (name) VALUES (?)";

        try(Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            statement.executeUpdate();
        }
    }

    public void incrementWins(String name) throws SQLException {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres");
        }

        String sql = "UPDATE players SET wins = wins + 1 WHERE name = ?";

        try(Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());
            int updatedRows = statement.executeUpdate();

            if(updatedRows == 0) {
                throw new IllegalArgumentException("A játékos nem található " + name);
            }
        }
    }

    public boolean playerExists(String name) throws SQLException {
        if(name == null || name.isBlank()) {
            throw new IllegalArgumentException("A játékos neve nem lehet üres");
        }

        String sql = "SELECT COUNT(*) FROM players WHERE name = ?";

        try(Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name.trim());

            try(var resultSet = statement.executeQuery()) {
                return resultSet.next() && resultSet.getInt(1) > 0;
            }
        }
    }

    public List<String> getHighScores() throws SQLException {
        String sql = "SELECT name, wins FROM players ORDER BY wins DESC, name ASC";
        List<String> highScores = new ArrayList<>();
        try(Connection connection = databaseManager.connect();
        PreparedStatement statement = connection.prepareStatement(sql);
        var resultSet = statement.executeQuery()) {
            while(resultSet.next()) {
                String name = resultSet.getString("name");
                int wins = resultSet.getInt("wins");
                highScores.add(name + " - " + wins + " győzelem");
            }
        }

        return highScores;
    }
}
