package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GameServiceTest {
    private final GameService gameService = new GameService();

    @Test
    void shouldSwitchToAiAfterHumanMove() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,1);
        GameState result = gameService.playTurn(gameState,move);
        assertEquals(PlayerType.AI, result.getCurrentPlayer());
        assertEquals(new Position(2, 2), result.getBoard().getVehicleById("A").getPosition());
    }

    @Test
    void shouldSwitchToHumanAfterAiMove() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN), new Vehicle("B", 2,Orientation.VERTICAL,new Position(0, 4), PlayerType.AI)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.AI, humanExit, aiExit);
        Move move = new Move("B",Direction.DOWN,1);
        GameState result = gameService.playTurn(gameState,move);
        assertEquals(PlayerType.HUMAN, result.getCurrentPlayer());
        assertEquals(new Position(1, 4), result.getBoard().getVehicleById("B").getPosition());
    }

    @Test
    void shouldRejectMoveAfterGameHasEnded() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit,PlayerType.HUMAN);
        Move move = new Move("A",Direction.RIGHT,1);
        assertThrows(IllegalStateException.class, () -> gameService.playTurn(gameState, move));
    }

    @Test
    void shouldNotSwitchPlayerAfterInvalidMove() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move invalidMove = new Move("A", Direction.UP, 1);
        assertThrows(IllegalArgumentException.class, () -> gameService.playTurn(gameState, invalidMove));
        assertEquals(PlayerType.HUMAN, gameState.getCurrentPlayer());
        assertEquals(new Position(2,1), gameState.getBoard().getVehicleById("A").getPosition());
    }

    @Test
    void shouldExecuteAiTurnAndSwitchToHuman() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(0,1),PlayerType.HUMAN), new Vehicle("B", 2,Orientation.VERTICAL,new Position(0, 4), PlayerType.AI)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.AI, humanExit, aiExit);
        GameState result = gameService.playAiTurn(gameState);
        assertEquals(PlayerType.HUMAN, result.getCurrentPlayer());
        assertNull(result.getWinner());
        assertNotSame(gameState.getBoard(), result.getBoard());
    }
}
