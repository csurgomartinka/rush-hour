package hu.csurgo.rushhour.io;

import hu.csurgo.rushhour.model.*;

public class BoardRenderer {
    public void render(Board board) {
        if(board == null) {
            throw new IllegalArgumentException("A tábla nem lehet üres");
        }

        int rows = board.getSize().getRows();
        int columns = board.getSize().getColumns();

        System.out.print("  ");

        for(int column = 0; column < columns; column++) {
            System.out.print((char) ('a' + column) + "   ");
        }

        System.out.println();

        for(int row = 0; row < rows; row++){
            printBorder(columns);

            System.out.print((row + 1) + " |");

            for(int column = 0; column < columns; column++){
                String vehicleId = getVehicleAt(board, row, column);

                System.out.print(" " + vehicleId + " |");
            }
            System.out.println();
        }
        printBorder(columns);
    }

    private  void printBorder(int columns) {
        System.out.print(" +");

        for(int column = 0; column < columns; column++) {
            System.out.print("---+");
        }

        System.out.println();
    }

    private String getVehicleAt(Board board, int row, int column) {
        for(Vehicle vehicle : board.getVehicles()) {
            int vehicleRow = vehicle.getPosition().getRow();
            int vehicleColumn = vehicle.getPosition().getColumn();

            if(vehicle.getOrientation() == Orientation.HORIZONTAL) {
                if(row == vehicleRow && column >= vehicleColumn && column < vehicleColumn + vehicle.getLength()) {
                    return vehicle.getId();
                }
            }
            else{
                if(column == vehicleColumn && row >= vehicleRow && row < vehicleRow + vehicle.getLength()) {
                    return vehicle.getId();
                }
            }
        }
        return " ";
    }
}
