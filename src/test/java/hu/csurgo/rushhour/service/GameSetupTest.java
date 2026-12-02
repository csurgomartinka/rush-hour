package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.GameState;
import hu.csurgo.rushhour.model.PlayerType;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GameSetupTest {
    private final GameSetup gameSetup = new GameSetup();

    @Test
    void shouldCreateDefaultGame() {
        GameState gameState = gameSetup.createDefaultGame();
        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getSize().getRows());
        assertEquals(6, gameState.getBoard().getSize().getColumns());
        assertEquals(6, gameState.getBoard().getVehicles().size());
        assertEquals(PlayerType.HUMAN, gameState.getCurrentPlayer());
    }
}
