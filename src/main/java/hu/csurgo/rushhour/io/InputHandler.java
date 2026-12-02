package hu.csurgo.rushhour.io;

import java.util.Scanner;
import hu.csurgo.rushhour.model.Direction;
import hu.csurgo.rushhour.model.Move;

public class InputHandler {
    private final Scanner scanner;

    public InputHandler() {
        this.scanner = new Scanner(System.in);
    }

    public String readInput() {
        return scanner.nextLine().trim();
    }

    public Move parseMove(String input) {
        if(input == null || input.isBlank()) {
            throw new IllegalArgumentException("A parancs nem lehet üres");
        }

        String[] parts = input.trim().split("\\s+");

        if(parts.length != 3) {
            throw new IllegalArgumentException("Hibás formátum");
        }

        String vehicleId = parts[0];
        Direction direction;

        try{
            direction = Direction.valueOf(parts[1].toUpperCase());
        }
        catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("Ismeretlen irány: " + parts[1]);
        }

        int distance;

        try{
            distance = Integer.parseInt(parts[2]);
        }
        catch (NumberFormatException exception) {
            throw new IllegalArgumentException("A távolságnak egész számnak kell lennie");
        }

        return new Move(vehicleId, direction, distance);
    }

    public void printInstructions() {
        System.out.println();
        System.out.println("Lépések megadása (JARMU IRANY TAVOLSAG)");
        System.out.println();
    }
}
