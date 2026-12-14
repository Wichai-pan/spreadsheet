package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;


public class Range implements Argument {
    private final Coordinate from;
    private final Coordinate to;

    public Range(Coordinate from, Coordinate to) {
        this.from = from;
        this.to = to;
    }

    @Override
    public List<Double> values(CellValues cells) {
        List<Double> values = new ArrayList<>();
        for (Coordinate c : coordinates()) {
            values.add(cells.numberAt(c));
        }

        return values;
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
        references.addAll(coordinates());
    }

    private List<Coordinate> coordinates() {
        int firstColumn = Math.min(from.getColumn(), to.getColumn());
        int lastColumn = Math.max(from.getColumn(), to.getColumn());
        int firstRow = Math.min(from.getRow(), to.getRow());
        int lastRow = Math.max(from.getRow(), to.getRow());
        List<Coordinate> list = new ArrayList<>();
        for (int row = firstRow; row <= lastRow; row++) {
            for (int column = firstColumn; column <= lastColumn; column++) {
                list.add(new Coordinate(column, row));
            }
        }
        return list;
    }
}