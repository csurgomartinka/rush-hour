package hu.csurgo.rushhour.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public final class Board {
    private final BoardSize size;
    private final List<Vehicle> vehicles;

    public Board(BoardSize size, List<Vehicle> vehicles) {
        if(size == null || vehicles == null) {
            throw new IllegalArgumentException("A tábla adatai nem lehetnek üresek");
        }

        this.size = size;
        this.vehicles = new ArrayList<>(vehicles);

        validateUniqueIds();
        validateVehicleBounds();
        validateVehicleOverlaps();
    }

    public BoardSize getSize() {
        return size;
    }

    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    public Vehicle getVehicleById(String id) {
        for(Vehicle vehicle : vehicles) {
            if(vehicle.getId().equals(id)) {
                return vehicle;
            }
        }
        return null;
    }

    private void validateUniqueIds() {
        Set<String> ids = new HashSet<>();

        for(Vehicle vehicle : vehicles) {
            if(vehicle == null) {
                throw new IllegalArgumentException("A járműlista nem lehet üres");
            }

            if(!ids.add(vehicle.getId())) {
                throw new IllegalArgumentException("Duplikált járműazonosító: " + vehicle.getId());
            }
        }
    }

    private void validateVehicleBounds() {
        for(Vehicle vehicle : vehicles) {
            int row = vehicle.getPosition().getRow();
            int column = vehicle.getPosition().getColumn();
            int length = vehicle.getLength();

            if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
                if(column + length > size.getColumns() || row >= size.getRows()) {
                    throw new IllegalArgumentException("A jármű kilóg a tábláról " + vehicle.getId());
                }
            }
            else {
                if(row + length > size.getRows() || column >= size.getColumns()) {
                    throw new IllegalArgumentException("A jármű kilóg a tábláról " + vehicle.getId());
                }
            }
        }
    }

    private void validateVehicleOverlaps() {
        for(int i = 0; i < vehicles.size(); i++) {
            Vehicle first = vehicles.get(i);

            for(int j = i + 1; j < vehicles.size(); j++) {
                Vehicle second = vehicles.get(j);

                for(int a = 0; a < first.getLength(); a++) {
                    Position firstPosition = getVehiclePosition(first, a);

                    for(int b = 0; b < second.getLength(); b++) {
                        Position secondPosition = getVehiclePosition(second, b);

                        if(firstPosition.equals(secondPosition)) {
                            throw new IllegalArgumentException("A járművek átfedik egymást: " + first.getId() + " és " + second.getId());
                        }
                    }
                }
            }
        }
    }

    private Position getVehiclePosition(Vehicle vehicle, int offset) {
        int row = vehicle.getPosition().getRow();
        int column = vehicle.getPosition().getColumn();

        if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
            column += offset;
        }
        else {
            row += offset;
        }
        return new Position(row, column);
    }
}
