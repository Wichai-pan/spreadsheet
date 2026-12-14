package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.Set;

public class BinaryOperation implements Expression {
    private final char operator;
    private final Expression left;
    private final Expression right;

    public BinaryOperation(char operator, Expression left, Expression right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override
    public double evaluate(CellValues cells) {
        double a = left.evaluate(cells);
        double b = right.evaluate(cells);
        switch (operator) {
            case '+':
                return a + b;
            case '-':
                return a - b;
            case '*':
                return a * b;
            default:
                if (b == 0) {
                    throw new EvaluationException("Division by zero");
                }
                return a / b;
        }
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
        left.collectReferences(references);
        right.collectReferences(references);
    }
}