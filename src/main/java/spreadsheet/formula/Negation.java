package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.Set;

public class Negation implements Expression {
    private final Expression operand;

    public Negation(Expression operand) {
        this.operand = operand;
    }

    @Override
    public double evaluate(CellValues cells) {
        return -operand.evaluate(cells);
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
        operand.collectReferences(references);
    }
}