package hu.csurgo.rushhour.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {
    @Test
    void shouldReturnNextPlayer() {
        Board board = new Board(new BoardSize(6, 6), List.of());
        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        assertEquals(PlayerType.AI, gameState.getNextPlayer());
    }

    @Test
    void shouldRejectNeutralCurrentPlayer() {
        Board board = new Board(new BoardSize(6, 6), List.of());
        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);
        assertThrows(IllegalArgumentException.class, () -> new GameState(board, PlayerType.NEUTRAL, humanExit, aiExit));
    }
}
