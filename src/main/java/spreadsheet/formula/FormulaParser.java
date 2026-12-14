package spreadsheet.formula;

public interface FormulaParser {

    // formula without '='
    Expression parse(String formula);
}