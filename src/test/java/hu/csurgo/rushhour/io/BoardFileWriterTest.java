package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.GameState;
import hu.csurgo.rushhour.service.GameSetup;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BoardFileWriterTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldWriteAndReadGameState() throws IOException {
        GameSetup gameSetup = new GameSetup();
        GameState original = gameSetup.createDefaultGame();
        BoardFileWriter writer = new BoardFileWriter();
        BoardFileReader reader = new BoardFileReader();
        Path file = tempDir.resolve("saved-board.txt");
        writer.write(original, file);
        GameState loaded = reader.read(file);
        assertEquals(original.getBoard().getSize().getColumns(), loaded.getBoard().getSize().getColumns());
        assertEquals(original.getBoard().getVehicles().size(), loaded.getBoard().getVehicles().size());
        assertEquals(original.getCurrentPlayer(), loaded.getCurrentPlayer());
        assertEquals(original.getHumanExit().getDirection(), loaded.getHumanExit().getDirection());
        assertEquals(original.getAiExit().getDirection(), loaded.getAiExit().getDirection());

        for(int i = 0; i < original.getBoard().getVehicles().size(); i++) {
            var originalVehicle = original.getBoard().getVehicles().get(i);
            var loadedVehicle = loaded.getBoard().getVehicles().get(i);
            assertEquals(originalVehicle.getId(), loadedVehicle.getId());
            assertEquals(originalVehicle.getLength(), loadedVehicle.getLength());
            assertEquals(originalVehicle.getOrientation(), loadedVehicle.getOrientation());
            assertEquals(originalVehicle.getPosition(), loadedVehicle.getPosition());
            assertEquals(originalVehicle.getOwner(), loadedVehicle.getOwner());
        }
    }
}
