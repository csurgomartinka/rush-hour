package hu.csurgo.rushhour.service;

import hu.csurgo.rushhour.model.*;
import java.util.List;

public class GameSetup {
    public GameState createDefaultGame() {
        Board board = new Board(new BoardSize(6, 6), List.of(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 0), PlayerType.HUMAN), new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 4), PlayerType.AI), new Vehicle("C", 2, Orientation.VERTICAL, new Position(0, 2), PlayerType.NEUTRAL), new Vehicle("D", 2, Orientation.VERTICAL, new Position(0, 4), PlayerType.NEUTRAL), new Vehicle("E", 2, Orientation.HORIZONTAL, new Position(0, 0), PlayerType.NEUTRAL), new Vehicle("F", 2, Orientation.HORIZONTAL, new Position(5, 1), PlayerType.NEUTRAL)));
        Exit humanExit = new Exit("A", new Position(2, 5), Direction.RIGHT);
        Exit aiExit = new Exit("B", new Position(3, 0), Direction.LEFT);
        return new GameState(board,PlayerType.HUMAN, humanExit, aiExit);
    }
}
