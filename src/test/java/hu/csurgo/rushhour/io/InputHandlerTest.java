package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.Direction;
import hu.csurgo.rushhour.model.Move;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class InputHandlerTest {
    private final InputHandler inputHandler = new InputHandler();

    @Test
    void shouldParseValidMove() {
        Move move = inputHandler.parseMove("A RIGHT 2");
        assertEquals("A", move.getVehicleId());
        assertEquals(Direction.RIGHT, move.getDirection());
        assertEquals(2, move.getDistance());
    }

    @Test
    void shouldRejectInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> inputHandler.parseMove("A RIGHT"));
    }

    @Test
    void shouldRejectInvalidDirection() {
        assertThrows(IllegalArgumentException.class, () -> inputHandler.parseMove("A DIAGONAL 2"));
    }

    @Test
    void shouldRejectInvalidDistance() {
        assertThrows(IllegalArgumentException.class, () -> inputHandler.parseMove("A RIGHT abc"));
    }

    @Test
    void shouldRejectEmptyInput() {
        assertThrows(IllegalArgumentException.class, () -> inputHandler.parseMove(""));
    }
}
