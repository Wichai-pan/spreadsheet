package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.Set;

public class CellReference implements Expression {
    private final Coordinate coordinate;

    public CellReference(Coordinate coordinate) {
        this.coordinate = coordinate;
    }

    @Override
    public double evaluate(CellValues cells) {
        return cells.numberAt(coordinate);
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
        references.add(coordinate);
    }
}
