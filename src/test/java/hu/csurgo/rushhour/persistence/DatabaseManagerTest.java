package hu.csurgo.rushhour.persistence;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import static org.junit.jupiter.api.Assertions.*;

class DatabaseManagerTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldCreatePlayersTable() throws Exception {
        Path databaseFile = tempDir.resolve("test.db");
        DatabaseManager databaseManager = new DatabaseManager("jdbc:sqlite:" + databaseFile);
        databaseManager.initializeDatabase();
        try(Connection connection = databaseManager.connect();
        var statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery("SELECT name FROM sqlite_master WHERE type='table' AND name='players'")) {
            assertTrue(resultSet.next());
            assertEquals("players", resultSet.getString("name"));
        }
    }
}
