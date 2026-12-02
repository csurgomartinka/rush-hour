package hu.csurgo.rushhour.ai;

import hu.csurgo.rushhour.model.*;
import hu.csurgo.rushhour.service.MovementService;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AiService {
    private final MovementService movementService;
    private final Random random;

    public AiService() {
        this.movementService = new MovementService();
        this.random = new Random();
    }

    public Move chooseMove(GameState gameState) {
        if(gameState == null) {
            throw new IllegalArgumentException("A játékállapot nem lehet null");
        }

        if(gameState.getWinner() != null) {
            throw new IllegalStateException("A játék már véget ért");
        }

        if(gameState.getCurrentPlayer() != PlayerType.AI) {
            throw new IllegalStateException("Most nem az AI következik");
        }

        List<List<Move>> availableMoves = new ArrayList<>();

        for(Vehicle vehicle : gameState.getBoard().getVehicles()) {
            List<Move> vehicleMoves = getPossibleMoves(gameState, vehicle);

            if(!vehicleMoves.isEmpty()) {
                availableMoves.add(vehicleMoves);
            }
        }

        if(availableMoves.isEmpty()) {
            throw new IllegalStateException("Az AI nem talál érvényes lépést");
        }

        List<Move> selectedVehicleMoves = availableMoves.get(random.nextInt(availableMoves.size()));

        return selectedVehicleMoves.get(random.nextInt(selectedVehicleMoves.size()));
    }
    private List<Move> getPossibleMoves(GameState gameState, Vehicle vehicle) {
        List<Move> possibleMoves = new ArrayList<>();

        Direction[] directions;

        if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
            directions = new Direction[]{ Direction.LEFT, Direction.RIGHT};
        }
        else {
            directions = new Direction[]{Direction.UP, Direction.DOWN};
        }

        int maxDistance;

        if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
            maxDistance = gameState.getBoard().getSize().getColumns();
        }
        else {
            maxDistance = gameState.getBoard().getSize().getRows();
        }

        for(Direction direction : directions) {
            for(int distance = 1; distance <= maxDistance; distance++) {
                Move move = new Move(vehicle.getId(), direction, distance);
                try {
                    GameState result = movementService.move(gameState, move);
                    possibleMoves.add(move);
                    if(result.getWinner() != null) {
                        break;
                    }
                }
                catch (IllegalArgumentException exception) {
                    break;
                }
            }
        }
        return possibleMoves;
    }
}
