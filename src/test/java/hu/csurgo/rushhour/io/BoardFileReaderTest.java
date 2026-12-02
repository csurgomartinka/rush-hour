package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.GameState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class BoardFileReaderTest {
    @TempDir
    Path tempDir;

    @Test
    void shouldReadBoardFromFile() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        GameState gameState = reader.read(Path.of("board.txt"));
        assertNotNull(gameState);
        assertEquals(6, gameState.getBoard().getSize().getRows());
        assertEquals(6, gameState.getBoard().getSize().getColumns());
        assertEquals(6, gameState.getBoard().getVehicles().size());
        assertEquals("HUMAN", gameState.getCurrentPlayer().name());
    }

    @Test
    void shouldThrowExceptionWhenFileDoesNotExist() {
        BoardFileReader reader = new BoardFileReader();
        Path missingFile = tempDir.resolve("missing-board.txt");
        assertThrows(IOException.class, () -> reader.read(missingFile));
    }

    @Test
    void shouldRejectInvalidBoardSize() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("invalid-size.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 0 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectFileWithoutCurrentPlayer() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("missing-player.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectDuplicateVehicleIds() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("duplicate-vehicles.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE A 2 HORIZONTAL 3 0 AI
                VEHICLE B 2 HORIZONTAL 0 2 NEUTRAL
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectBoardWithoutHumanTargetVehicle() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("missing-human-target.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                VEHICLE C 2 VERTICAL 0 2 NEUTRAL
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectBoardWithoutAiTargetVehicle() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("missing-ai-target.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE C 2 VERTICAL 0 2 NEUTRAL
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectHumanTargetWithWrongOwner() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("missing-human-owner.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 AI
                VEHICLE B 2 VERTICAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectExitWithWrongOrientation() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("wrong-exit-direction.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 UP
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectDuplicateBoardSize() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("duplicate-size.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                SIZE 8 8
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectDuplicateCurrentPlayer() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("duplicate-player.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                CURRENT_PLAYER AI
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectDuplicateHumanExit() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("duplicate-exit.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT A 2 4 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectUnknownExitVehicleId() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("unknown-exit.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                EXIT C 0 2 UP
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectFileWithoutBoardSize() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("missing-size.txt");
        java.nio.file.Files.writeString(invalidFile, """
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectMalformedSizeLine() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("malformed-size.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectMalformedCurrentPlayerLine() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("malformed-player.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectMalformedVehicleLine() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("malformed-vehicle.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectMalformedExitLine() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("malformed-exit.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectNeutralAsCurrentPlayer() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("neutral-player.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER NEUTRAL
                VEHICLE A 2 HORIZONTAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }

    @Test
    void shouldRejectInvalidVehicleOrientation() throws Exception {
        BoardFileReader reader = new BoardFileReader();
        Path invalidFile = tempDir.resolve("invalid-orientation.txt");
        java.nio.file.Files.writeString(invalidFile, """
                SIZE 6 6
                CURRENT_PLAYER HUMAN
                VEHICLE A 2 DIAGONAL 2 0 HUMAN
                VEHICLE B 2 HORIZONTAL 3 4 AI
                EXIT A 2 5 RIGHT
                EXIT B 3 0 LEFT
                """);
        assertThrows(IllegalArgumentException.class, () -> reader.read(invalidFile));
    }
}
