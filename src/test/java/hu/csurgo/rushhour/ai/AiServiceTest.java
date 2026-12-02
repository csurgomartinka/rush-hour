package hu.csurgo.rushhour.ai;

import hu.csurgo.rushhour.model.*;
import hu.csurgo.rushhour.service.MovementService;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

class AiServiceTest {
    private final AiService aiService = new AiService();

    @Test
    void shouldChooseValidMove() {
        Board board = new Board(new BoardSize(6,6),List.of(new Vehicle("A",2,Orientation.HORIZONTAL, new Position(2,1),PlayerType.HUMAN), new Vehicle("B", 2,Orientation.VERTICAL,new Position(0, 4), PlayerType.AI)));
        Exit humanExit = new Exit("A", new Position(2,5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(5,0), Direction.LEFT);
        GameState gameState = new GameState(board, PlayerType.AI, humanExit, aiExit);
        Move selectedMove = aiService.chooseMove(gameState);
        assertNotNull(selectedMove);
        Vehicle selectedVehicle = board.getVehicleById(selectedMove.getVehicleId());
        assertNotNull(selectedVehicle);
        if(selectedVehicle.getOrientation() == Orientation.HORIZONTAL) {
            assertTrue(selectedMove.getDirection() == Direction.LEFT || selectedMove.getDirection() == Direction.RIGHT);
        }
        else {
            assertTrue(selectedMove.getDirection() == Direction.UP || selectedMove.getDirection() == Direction.DOWN);
        }
        assertDoesNotThrow(() -> new MovementService().move(gameState, selectedMove));
    }
}
