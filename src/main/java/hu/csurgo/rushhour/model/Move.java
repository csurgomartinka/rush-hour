package hu.csurgo.rushhour.model;

public final class Move {
    private final String vehicleId;
    private final Direction direction;
    private final int distance;

    public Move(String vehicleId, Direction direction, int distance) {
        if(vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("A jármű azonosítója nem lehet üres");
        }

        if(distance <= 0) {
            throw new IllegalArgumentException("A mozgás távolságának pozitívnak kell lennie");
        }

        this.vehicleId = vehicleId;
        this.direction = direction;
        this.distance = distance;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getDistance() {
        return distance;
    }
}
