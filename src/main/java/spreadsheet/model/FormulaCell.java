package spreadsheet.model;

import spreadsheet.formula.CellValues;
import spreadsheet.formula.EvaluationException;
import spreadsheet.formula.Expression;

import java.util.HashSet;
import java.util.Set;

public class FormulaCell extends Cell {
    private final String formula;
    private final Expression expression;
    private Double value;

    public FormulaCell(String formula, Expression expression) {
        this.formula = formula;
        this.expression = expression;
    }

    public void recompute(CellValues cells) {
        try {
            double result = expression.evaluate(cells);
            value = Double.isFinite(result) ? result : null;
        } catch (EvaluationException e) {
            value = null;
        }
    }

    public Set<Coordinate> getReferences() {
        Set<Coordinate> references = new HashSet<>();
        expression.collectReferences(references);
        return references;
    }

    @Override
    public String getContent() {
        return formula;
    }

    @Override
    public String getValueText() {
        return value == null ? "#ERROR" : NumberCell.format(value);
    }

    @Override
    public double getNumber() {
        if (value == null) {
            throw new EvaluationException("Error in a referenced cell");
        }
        return value;
    }
}