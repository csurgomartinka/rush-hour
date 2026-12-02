package hu.csurgo.rushhour.model;

import java.util.Objects;

public final class BoardSize {

    private final int rows;
    private final int columns;

    public BoardSize(int rows, int columns) {
        if(rows <= 0 || columns <=0) {
            throw new IllegalArgumentException("A tábla méretei csak pozitívak lehetnek");
        }

        this.rows = rows;
        this.columns = columns;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows,columns);
    }

    @Override
    public String toString() {
        return "BoardSize{" + "rows=" + rows + ", columns=" + columns + '}';
    }
}
