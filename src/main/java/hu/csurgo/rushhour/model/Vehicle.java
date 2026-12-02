package hu.csurgo.rushhour.model;

public final class Vehicle {
    private final String id;
    private final int length;
    private final Orientation orientation;
    private final Position position;
    private final PlayerType owner;

    public Vehicle(String id, int length, Orientation orientation, Position position, PlayerType owner) {
        if(id == null || id.isBlank()){
            throw new IllegalArgumentException("A jármű azonosítója nem lehet üres");
        }

        if(length < 2) {
            throw new IllegalArgumentException("A jármű hossza legalább 2 mező hosszú legyen");
        }

        if(orientation == null || position == null || owner == null) {
            throw new IllegalArgumentException("A jármű adatai nem lehetnek üresek");
        }

        this.id = id;
        this.length = length;
        this.orientation = orientation;
        this.position = position;
        this.owner = owner;
    }

    public String getId() {
        return id;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation(){
        return orientation;
    }

    public Position getPosition() {
        return position;
    }

    public PlayerType getOwner() {
        return owner;
    }
}
