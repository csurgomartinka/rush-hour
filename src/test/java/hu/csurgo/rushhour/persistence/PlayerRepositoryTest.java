package hu.csurgo.rushhour.persistence;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import static org.junit.jupiter.api.Assertions.*;

class PlayerRepositoryTest {
    @TempDir
    Path tempDir;

    private PlayerRepository playerRepository;
    private DatabaseManager databaseManager;

    @BeforeEach
    void setUp() throws Exception {
        Path databaseFile = tempDir.resolve("test.db");
        databaseManager = new DatabaseManager("jdbc:sqlite:" + databaseFile);
        databaseManager.initializeDatabase();
        playerRepository = new PlayerRepository(databaseManager);
    }

    @Test
    void shouldAddPlayer() throws Exception {
        playerRepository.addPlayer("Martin");

        try(Connection connection = databaseManager.connect();
        var statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery("SELECT name, wins FROM players WHERE name = 'Martin'")) {
            assertTrue(resultSet.next());
            assertEquals("Martin", resultSet.getString("name"));
            assertEquals(0, resultSet.getInt("wins"));
        }
    }

    @Test
    void shouldRejectNullPlayerName() {
        assertThrows(IllegalArgumentException.class, () -> playerRepository.addPlayer(null));
    }

    @Test
    void shouldRejectDuplicatePlayerName() throws Exception {
        playerRepository.addPlayer("Martin");

        assertThrows(java.sql.SQLException.class, () -> playerRepository.addPlayer("Martin"));
    }

    @Test
    void shouldIncrementPlayerWins() throws Exception {
        playerRepository.addPlayer("Martin");
        playerRepository.incrementWins("Martin");
        playerRepository.incrementWins("Martin");

        try(Connection connection = databaseManager.connect();
        var statement = connection.createStatement();
        ResultSet resultSet = statement.executeQuery("SELECT wins FROM players WHERE name = 'Martin'")) {
            assertTrue(resultSet.next());
            assertEquals(2, resultSet.getInt("wins"));
        }
    }

    @Test
    void shouldRejectUnknownPlayerWhenIncrementingWins() {
        assertThrows(IllegalArgumentException.class, () -> playerRepository.incrementWins("Unknown"));
    }

    @Test
    void shouldRejectEmptyNameWhenIncrementingWins() {
        assertThrows(IllegalArgumentException.class, () -> playerRepository.incrementWins(""));
    }

    @Test
    void shouldReturnHighScoresInDescendingOrder() throws Exception {
        playerRepository.addPlayer("Martin");
        playerRepository.addPlayer("Péter");
        playerRepository.addPlayer("Anna");

        playerRepository.incrementWins("Martin");
        playerRepository.incrementWins("Martin");
        playerRepository.incrementWins("Martin");

        playerRepository.incrementWins("Péter");
        playerRepository.incrementWins("Péter");

        playerRepository.incrementWins("Anna");

        var highScores = playerRepository.getHighScores();

        assertEquals(3, highScores.size());
        assertEquals("Martin - 3 győzelem", highScores.get(0));
        assertEquals("Péter - 2 győzelem", highScores.get(1));
        assertEquals("Anna - 1 győzelem", highScores.get(2));
    }

    @Test
    void shouldReturnEmptyHighScoresWhenNoPlayerExist() throws Exception {
        var highScores = playerRepository.getHighScores();
        assertTrue(highScores.isEmpty());
    }

    @Test
    void shouldReturnTrueWhenPlayerExists() throws Exception {
        playerRepository.addPlayer("Martin");
        assertTrue(playerRepository.playerExists("Martin"));
    }

    @Test
    void shouldReturnFalseWhenPlayerDoesNotExist() throws Exception {
        assertFalse(playerRepository.playerExists("Martin"));
    }
}