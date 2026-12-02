package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.Game;
import hu.csurgo.rushhour.model.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class BoardFileReader {
    public GameState read(Path path) throws IOException {
        List<String> lines = Files.readAllLines(path);
        BoardSize boardSize = null;
        PlayerType currentPlayer = null;
        List<Vehicle> vehicles = new ArrayList<>();
        Exit humanExit = null;
        Exit aiExit = null;

        for(String line : lines) {
            String trimmedLine = line.trim();

            if(trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                continue;
            }

            String[] parts = trimmedLine.split("\\s");

            switch (parts[0].toUpperCase()) {
                case "SIZE" -> {
                    if(boardSize != null) {
                        throw new IllegalArgumentException("A SIZE sor többször szerepel");
                    }
                    boardSize = parseBoardSize(parts);
                }
                case "CURRENT_PLAYER" -> {
                    if(currentPlayer != null) {
                        throw new IllegalArgumentException("A CURRENT_PLAYER sor többször szerepel");
                    }
                    currentPlayer = parseCurrentPlayer(parts);
                }
                case "VEHICLE" -> vehicles.add(parseVehicle(parts));
                case "EXIT" -> {
                    Exit exit = parseExit(parts);
                    if(exit.getVehicleId().equals("A")) {
                        if(humanExit != null) {
                            throw new IllegalArgumentException("Az A jármű kijárata többször szerepel");
                        }
                        humanExit = exit;
                    } else if(exit.getVehicleId().equals("B")) {
                        if(aiExit != null) {
                            throw new IllegalArgumentException("A B jármű kijárata többször szerepel");
                        }
                        aiExit = exit;
                    }
                    else {
                        throw new IllegalArgumentException("Csak az A és B járműnek lehet kijárata");
                    }
                }
                default -> throw new IllegalArgumentException("Ismeretlen utasítás " + parts[0]);
            }
        }

        if(boardSize == null) {
            throw new IllegalArgumentException("Hiányzik a SIZE sor");
        }
        if(currentPlayer == null) {
            throw new IllegalArgumentException("Hiányzik a CURRENT_PLAYER sor");
        }
        if(humanExit == null || aiExit == null) {
            throw new IllegalArgumentException("Hiányzik valamelyik EXIT sor");
        }

        Vehicle humanVehicle = vehicles.stream().filter(vehicle -> vehicle.getId().equals("A")).findFirst().orElseThrow(() -> new IllegalArgumentException("Hiányzik az A jármű"));
        Vehicle aiVehicle = vehicles.stream().filter(vehicle -> vehicle.getId().equals("B")).findFirst().orElseThrow(() -> new IllegalArgumentException("Hiányzik a B jármű"));

        if(humanVehicle.getOwner() != PlayerType.HUMAN) {
            throw new IllegalArgumentException("Az A jármű tulajdonosa HUMAN kell legyen");
        }
        if(aiVehicle.getOwner() != PlayerType.AI) {
            throw new IllegalArgumentException("A B jármű tulajdonosa AI kell legyen");
        }

        if(humanVehicle.getOrientation() == Orientation.HORIZONTAL && humanExit.getDirection() != Direction.LEFT && humanExit.getDirection() != Direction.RIGHT) {
            throw new IllegalArgumentException("Az A jármű kijáratának vízszintesnek kell lennie");
        }
        if(humanVehicle.getOrientation() == Orientation.VERTICAL && humanExit.getDirection() != Direction.UP && humanExit.getDirection() != Direction.DOWN) {
            throw new IllegalArgumentException("Az A jármű kijáratának függőlegesnek kell lennie");
        }

        if(aiVehicle.getOrientation() == Orientation.HORIZONTAL && aiExit.getDirection() != Direction.LEFT && aiExit.getDirection() != Direction.RIGHT) {
            throw new IllegalArgumentException("A B jármű kijáratának vízszintesnek kell lennie");
        }
        if(aiVehicle.getOrientation() == Orientation.VERTICAL && aiExit.getDirection() != Direction.UP && aiExit.getDirection() != Direction.DOWN) {
            throw new IllegalArgumentException("A B jármű kijáratának függőlegesnek kell lennie");
        }

        validateExit(humanExit, humanVehicle, boardSize);
        validateExit(aiExit, aiVehicle, boardSize);

        Board board = new Board(boardSize, vehicles);

        return new GameState(board, currentPlayer, humanExit, aiExit);
    }

    private BoardSize parseBoardSize(String[] parts) {
        if(parts.length != 3) {
            throw new IllegalArgumentException("Hibás SIZE sor");
        }

        int rows = Integer.parseInt(parts[1]);
        int columns = Integer.parseInt(parts[2]);

        return new BoardSize(rows,columns);
    }

    private PlayerType parseCurrentPlayer(String[] parts) {
        if (parts.length != 2) {
            throw new IllegalArgumentException("Hibás CURRENT_PLAYER sor");
        }

        PlayerType player = PlayerType.valueOf(parts[1].toUpperCase());

        if(player == PlayerType.NEUTRAL) {
            throw new IllegalArgumentException("A játékos nem lehet NEUTRAL");
        }

        return player;
    }

    private Vehicle parseVehicle(String[] parts) {
        if(parts.length != 7) {
            throw new IllegalArgumentException("Hibás VEHICLE sor");
        }

        String id = parts[1];
        int length = Integer.parseInt(parts[2]);
        Orientation orientation = Orientation.valueOf(parts[3].toUpperCase());
        int row = Integer.parseInt(parts[4]);
        int column = Integer.parseInt(parts[5]);
        PlayerType owner = PlayerType.valueOf(parts[6].toUpperCase());
        Position position = new Position(row, column);

        return new Vehicle(id, length, orientation, position,owner);
    }

    private Exit parseExit(String[] parts) {
        if(parts.length != 5) {
            throw new IllegalArgumentException("Hibás EXIT sor");
        }

        String vehicleId = parts[1];
        int row = Integer.parseInt(parts[2]);
        int column = Integer.parseInt(parts[3]);
        Direction direction = Direction.valueOf(parts[4].toUpperCase());
        Position position = new Position(row, column);

        return new Exit(vehicleId, position, direction);
    }

    private void validateExit(Exit exit, Vehicle vehicle, BoardSize boardSize) {
        Position vehiclePosition = vehicle.getPosition();
        Position exitPosition = exit.getPosition();

        if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if(exitPosition.getRow() != vehiclePosition.getRow()) {
                throw new IllegalArgumentException("A kijáratnak a jármű sorában kell lennie");
            }
            if(exit.getDirection() == Direction.LEFT && exitPosition.getColumn() != 0) {
                throw new IllegalArgumentException("A LEFT kijáratnak a tábla bal szélén kell lennie");
            }
            if(exit.getDirection() == Direction.RIGHT && exitPosition.getColumn() != boardSize.getColumns() - 1) {
                throw new IllegalArgumentException("A RIGHT kijáratnak a tábla jobb szélén kell lennie");
            }
        }
        else {
            if(exitPosition.getColumn() != vehiclePosition.getColumn()) {
                throw new IllegalArgumentException("A kijáratnak a jármű oszlopában kell lennie");
            }
            if(exit.getDirection() == Direction.UP && exitPosition.getRow() != 0) {
                throw new IllegalArgumentException("Az UP kijáratának a tábla felső szélén kell lennie");
            }
            if(exit.getDirection() == Direction.DOWN && exitPosition.getRow() != boardSize.getRows() - 1) {
                throw new IllegalArgumentException("A DOWN kijáratnak a tábla alsó szélén kell lennie");
            }
        }
    }
}
