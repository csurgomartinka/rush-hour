package hu.csurgo.rushhour.model;

public final class Exit {
    private final String vehicleId;
    private final Position position;
    private final Direction direction;

    public Exit(String vehicleId, Position position, Direction direction) {
        if(vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("A kijárathoz tartozó jármű azonosítója nem lehet üres");
        }

        if(position == null || direction == null) {
            throw new IllegalArgumentException("A kijárat adatai nem lehetnek üresek");
        }

        this.vehicleId = vehicleId;
        this.position = position;
        this.direction = direction;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public Position getPosition() {
        return position;
    }

    public Direction getDirection() {
        return direction;
    }
}
