package spreadsheet.model;

import java.util.regex.Pattern;
import spreadsheet.formula.FormulaParser;

public class CellFactory {
    private final FormulaParser parser;

    public CellFactory(FormulaParser parser) {
        this.parser = parser;
    }

    private static final Pattern NUMBER = Pattern.compile("[+-]?(\\d+(\\.\\d*)?|\\.\\d+)");

    public Cell create(String input) {
        String content = input.trim();
        if (content.isEmpty()) {
            return null;
        }
        if (content.startsWith("=")) {
            return new FormulaCell(content, parser.parse(content.substring(1)));
        }
        if (NUMBER.matcher(content).matches()) {
            double value = Double.parseDouble(content);
            if (Double.isFinite(value)) {
                return new NumberCell(value);
            }
        }
        return new TextCell(content);
    }
}