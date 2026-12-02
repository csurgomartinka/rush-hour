package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.*;
import org.junit.jupiter.api.Test;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BoardRenderTest {
    @Test
    void shouldRenderBoardWithVehicles() {
        Board board = new Board(new BoardSize(3, 4),List.of(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1,0), PlayerType.HUMAN), new Vehicle("B", 2, Orientation.VERTICAL, new Position(0, 3), PlayerType.AI)));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;

        try{
            System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));

            BoardRenderer renderer = new BoardRenderer();
            renderer.render(board);
        }
        finally {
            System.setOut(originalOut);
        }

        String result = output.toString(StandardCharsets.UTF_8);

        assertTrue(result.contains("a   b   c   d"));
        assertTrue(result.contains("A"));
        assertTrue(result.contains("B"));
    }

    @Test
    void shouldRejectNullBoard() {
        BoardRenderer renderer = new BoardRenderer();
        assertThrows(IllegalArgumentException.class, () -> renderer.render(null));
    }
}
