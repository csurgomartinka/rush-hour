package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.Game;
import hu.csurgo.rushhour.model.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WinConditionServiceTest {
    private final WinConditionService winConditionService = new WinConditionService();

    @Test
    void shouldReturnNullWhenThereIsNoWinner() {
        GameState gameState = new GameSetup().createDefaultGame();

        assertNull(winConditionService.checkWinner(gameState));
    }

    @Test
    void shouldReturnHumanWhenHumanIsWinner() {
        GameState initialState = new GameSetup().createDefaultGame();
        GameState gameState = new GameState(initialState.getBoard(), initialState.getCurrentPlayer(), initialState.getHumanExit(), initialState.getAiExit(), PlayerType.HUMAN);
        assertEquals(PlayerType.HUMAN, winConditionService.checkWinner(gameState));
    }

    @Test
    void shouldReturnAiWhenAiIsWinner() {
        GameState initialState = new GameSetup().createDefaultGame();
        GameState gameState = new GameState(initialState.getBoard(),initialState.getCurrentPlayer(),initialState.getHumanExit(),initialState.getAiExit(),PlayerType.AI);
        assertEquals(PlayerType.AI, winConditionService.checkWinner(gameState));
    }

    @Test
    void shouldRejectNullGameState() {
        assertThrows(IllegalArgumentException.class, () -> winConditionService.checkWinner(null));
    }
}
