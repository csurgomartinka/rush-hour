package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BoardFileWriter {
    public void write(GameState gameState, Path path) throws IOException {
        if(gameState == null || path == null) {
            throw new IllegalArgumentException("A játékállapot és a fájl elérési útja nem lehet üres");
        }

        StringBuilder content = new StringBuilder();

        Board board = gameState.getBoard();

        content.append("SIZE ").append(board.getSize().getRows()).append(" ").append(board.getSize().getColumns()).append(System.lineSeparator());
        content.append(System.lineSeparator());
        content.append("CURRENT_PLAYER ").append(gameState.getCurrentPlayer()).append(System.lineSeparator());
        content.append(System.lineSeparator());
        for(Vehicle vehicle : board.getVehicles()) {
            content.append("VEHICLE ").append(vehicle.getId()).append(" ").append(vehicle.getLength()).append(" ").append(vehicle.getOrientation()).append(" ").append(vehicle.getPosition().getRow()).append(" ").append(vehicle.getPosition().getColumn()).append(" ").append(vehicle.getOwner()).append(System.lineSeparator());
        }
        content.append(System.lineSeparator());
        Exit humanExit = gameState.getHumanExit();
        Exit aiExit = gameState.getAiExit();
        content.append("EXIT ").append(humanExit.getVehicleId()).append(" ").append(humanExit.getPosition().getRow()).append(" ").append(humanExit.getPosition().getColumn()).append(" ").append(humanExit.getDirection()).append(System.lineSeparator());
        content.append("EXIT ").append(aiExit.getVehicleId()).append(" ").append(aiExit.getPosition().getRow()).append(" ").append(aiExit.getPosition().getColumn()).append(" ").append(aiExit.getDirection()).append(System.lineSeparator());

        Files.writeString(path, content.toString());
    }
}
