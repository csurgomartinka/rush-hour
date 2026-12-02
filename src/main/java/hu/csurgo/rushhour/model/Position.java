package hu.csurgo.rushhour.model;

import java.util.Objects;

public final class Position {

    private final int row;
    private final int column;

    public Position(int row, int column) {
        if(row < 0 || column < 0) {
            throw new IllegalArgumentException("A koordináták nem lehetnek negatívak");
        }

        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public boolean equals(Object obj) {
        if(this == obj){
            return true;
        }

        if(!(obj instanceof Position other)) {
            return false;
        }

        return row == other.row && column == other.column;
    }

    @Override
    public String toString(){
        return "Position{" + "row=" + row + ", column=" + column + '}';
    }
}
