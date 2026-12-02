package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.*;

import java.util.ArrayList;
import java.util.List;

public class MovementService {
    private boolean canExit(Vehicle vehicle, Exit exit, Direction direction, int newRow, int newColumn, Board board) {
        if(exit == null || exit.getDirection() != direction) {
            return false;
        }

        Position exitPosition = exit.getPosition();

        int rows = board.getSize().getRows();
        int columns = board.getSize().getColumns();

        if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
            if(newRow != exitPosition.getRow()) {
                return false;
            }

            if(direction == Direction.RIGHT) {
                return exitPosition.getColumn() == columns -1 && newColumn + vehicle.getLength() > columns;
            }

            if(direction == Direction.LEFT) {
                return exitPosition.getColumn() == 0 && newColumn < 0;
            }
        }
        else {
            if(newColumn != exitPosition.getColumn()) {
                return false;
            }

            if(direction == Direction.DOWN) {
                return exitPosition.getRow() == rows - 1 && newRow + vehicle.getLength() > rows;
            }

            if(direction == Direction.UP) {
                return exitPosition.getRow() == 0 && newRow < 0;
            }
        }

        return false;
    }

    private Exit getExitForVehicle(GameState gameState, Vehicle vehicle) {
        if(gameState.getHumanExit().getVehicleId().equals(vehicle.getId())) {
            return gameState.getHumanExit();
        }

        if(gameState.getAiExit().getVehicleId().equals(vehicle.getId())) {
            return gameState.getAiExit();
        }

        return null;
    }

    public GameState move(GameState gameState, Move move) {
        if(gameState == null || move == null) {
            throw new IllegalArgumentException("A tábla és a mozgás nem lehet üres");
        }

        Board board = gameState.getBoard();

        Vehicle vehicle = board.getVehicleById(move.getVehicleId());

        if(vehicle == null) {
            throw new IllegalArgumentException("Nem található ilyen jármű: " + move.getVehicleId());
        }

        Direction direction = move.getDirection();

        boolean horizontal = vehicle.getOrientation() == Orientation.HORIZONTAL;

        if(horizontal && (direction == Direction.UP || direction == Direction.DOWN)) {
            throw new IllegalArgumentException("A vízszintes jármű csak jobbra vagy balra mozoghat");
        }

        if(!horizontal && (direction == Direction.LEFT || direction == Direction.RIGHT)) {
            throw new IllegalArgumentException("A függőleges jármű csak fel vagy le mozoghat");
        }

        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();

        for(int step = 1; step <= move.getDistance(); step++) {
            int newRow = row;
            int newColumn = column;

            switch (direction) {
                case UP -> newRow--;
                case DOWN -> newRow++;
                case LEFT -> newColumn--;
                case RIGHT -> newColumn++;
            }

            int leadingRow = newRow;
            int leadingColumn = newColumn;

            if(horizontal && direction == Direction.RIGHT) {
                leadingColumn += vehicle.getLength() - 1;
            }
            else if(!horizontal && direction == Direction.DOWN) {
                leadingRow += vehicle.getLength() - 1;
            }

            if(leadingRow < 0 || leadingRow >= board.getSize().getRows() || leadingColumn < 0 || leadingColumn >= board.getSize().getColumns()) {
                Exit exit = getExitForVehicle(gameState, vehicle);

                if(canExit(vehicle,exit,direction,newRow,newColumn,board)) {
                    PlayerType winner = vehicle.getOwner();

                    return new GameState(board,gameState.getCurrentPlayer(),gameState.getHumanExit(),gameState.getAiExit(),winner);
                }
                throw new IllegalArgumentException("A jármű nem hagyhatja el a táblát ezen a kijáraton");
            }

            Position leadingPosition = new Position(leadingRow, leadingColumn);

            if(isOccupied(board, leadingPosition, vehicle.getId())) {
                throw new IllegalArgumentException("A mozgás útjában egy másik jármű áll");
            }

            row = newRow;
            column = newColumn;
        }

        Vehicle movedVehicle = new Vehicle(vehicle.getId(), vehicle.getLength(), vehicle.getOrientation(), new Position(row, column), vehicle.getOwner());

        List<Vehicle> updatedVehicles = new ArrayList<>(board.getVehicles());

        updatedVehicles.removeIf(current -> current.getId().equals(vehicle.getId()));

        updatedVehicles.add(movedVehicle);

        Board updatedBoard = new Board(board.getSize(), updatedVehicles);

        return new GameState(updatedBoard, gameState.getCurrentPlayer(), gameState.getHumanExit(), gameState.getAiExit());
    }

    private boolean isInsideBoard(Board board, Position position) {
        return position.getRow() >= 0 && position.getRow() < board.getSize().getRows() && position.getColumn() >= 0 && position.getColumn() < board.getSize().getColumns();
    }

    private boolean isOccupied(Board board, Position position, String ignoredVehicleId) {
        for(Vehicle vehicle : board.getVehicles()) {
            if(vehicle.getId().equals(ignoredVehicleId)) {
                continue;
            }

            int row = vehicle.getPosition().getRow();
            int column = vehicle.getPosition().getColumn();

            for(int i = 0; i < vehicle.getLength(); i++) {
                int occupiedRow = row;
                int occupiedColumn = column;

                if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
                    occupiedColumn += i;
                }
                else {
                    occupiedRow += i;
                }

                if(position.getRow() == occupiedRow && position.getColumn() == occupiedColumn) {
                    return true;
                }
            }
        }
        return false;
    }
}
