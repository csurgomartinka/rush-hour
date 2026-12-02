package hu.csurgo.rushhour.model;

import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BoardTest {
    @Test
    void shouldRejectDuplicateVehicleIds() {
        Vehicle first = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(0, 0), PlayerType.HUMAN);
        Vehicle second = new Vehicle("A", 2, Orientation.VERTICAL, new Position(2,2), PlayerType.AI);
        assertThrows(IllegalArgumentException.class, () -> new Board(new BoardSize(6, 6), List.of(first, second)));
    }

    @Test
    void shouldRejectVehicleOutsideBoard() {
        Vehicle vehicle = new Vehicle("A", 3, Orientation.HORIZONTAL, new Position(2, 4), PlayerType.HUMAN);
        assertThrows(IllegalArgumentException.class, () -> new Board(new BoardSize(6, 6), List.of(vehicle)));
    }

    @Test
    void shouldRejectOverlappingVehicles() {
        Vehicle first = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2,1), PlayerType.HUMAN);
        Vehicle second = new Vehicle("B", 2, Orientation.VERTICAL, new Position(1,2), PlayerType.AI);
        assertThrows(IllegalArgumentException.class, () -> new Board(new BoardSize(6, 6), List.of(first, second)));
    }
}
