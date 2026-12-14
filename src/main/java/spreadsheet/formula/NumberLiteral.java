package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.Set;

public class NumberLiteral implements Expression {
    private final double value;

    public NumberLiteral(double value) {
        this.value = value;
    }

    @Override
    public double evaluate(CellValues cells) {
        return value;
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
    }
}