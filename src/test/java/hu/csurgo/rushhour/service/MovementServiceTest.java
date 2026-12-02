package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MovementServiceTest {
    private final MovementService movementService = new MovementService();

    @Test
    void humanVehicleShouldWinWhenLeavingThroughCorrectExit() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,4),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,1);
        GameState result = movementService.move(gameState,move);
        assertEquals(PlayerType.HUMAN, result.getWinner());
    }

    @Test
    void shouldRejectMoveForUnkownVehicle() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("X",Direction.RIGHT,1);
        assertThrows(IllegalArgumentException.class, () -> movementService.move(gameState, move));
    }

    @Test
    void shouldRejectMoveWhenAnotherVehicleBlocksTheWas() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN), new Vehicle("B", 2, Orientation.VERTICAL, new Position(1,3), PlayerType.NEUTRAL)));
        Exit humanExit = new Exit("A",new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,1);
        assertThrows(IllegalArgumentException.class, () -> movementService.move(gameState, move));
    }

    @Test
    void shouldRejectMoveOutsideBoardWithoutExit() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.LEFT,2);
        assertThrows(IllegalArgumentException.class, () -> movementService.move(gameState,move));
    }

    @Test
    void shouldRejectMovementInWrongDirection() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.UP,1);
        assertThrows(IllegalArgumentException.class, () -> movementService.move(gameState, move));
    }

    @Test
    void shouldMoveVehicleToNewPosition() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,1);
        GameState result = movementService.move(gameState, move);
        Vehicle movedVehicle = result.getBoard().getVehicleById("A");
        assertEquals(new Position(2, 2), movedVehicle.getPosition());
        assertNull(result.getWinner());
        assertEquals(new Position(2, 1), board.getVehicleById("A").getPosition());
    }

    @Test
    void shouldMoveVehicleMultipleCells() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,0),PlayerType.HUMAN)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,2);
        GameState result = movementService.move(gameState, move);
        Vehicle movedVehicle = result.getBoard().getVehicleById("A");
        assertEquals(new Position(2, 2), movedVehicle.getPosition());
        assertNull(result.getWinner());
    }

    @Test
    void shouldRejectMultipleCellMoveWhenBlocked() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,0),PlayerType.HUMAN), new Vehicle("B", 2, Orientation.VERTICAL, new Position(1, 3), PlayerType.NEUTRAL)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.HUMAN, humanExit, aiExit);
        Move move = new Move("A",Direction.RIGHT,2);
        assertThrows(IllegalArgumentException.class, () -> movementService.move(gameState, move));
        assertEquals(new Position(2, 0), board.getVehicleById("A").getPosition());
    }
}
