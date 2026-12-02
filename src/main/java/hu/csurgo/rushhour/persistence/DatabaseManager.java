package hu.csurgo.rushhour.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseManager {
    private final String databaseUrl;

    public DatabaseManager() {
        this("jdbc:sqlite:rushhour.db");
    }

    public DatabaseManager(String databaseUrl) {
        this.databaseUrl = databaseUrl;
    }

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(databaseUrl);
    }

    public void initializeDatabase() throws SQLException {
        String sql = """
                CREATE TABLE IF NOT EXISTS players (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE,
                wins INTEGER NOT NULL DEFAULT 0
                )
                """;
        try(Connection connection = connect();
        var statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
