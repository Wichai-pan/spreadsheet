package spreadsheet.model;

import spreadsheet.formula.EvaluationException;

public class TextCell extends Cell {
    private final String text;

    public TextCell(String text) {
        this.text = text;
    }

    @Override
    public String getContent() {
        return text;
    }

    @Override
    public String getValueText() {
        return text;
    }

    @Override
    public double getNumber() {
        throw new EvaluationException("Text used in a formula: " + text);
    }
}