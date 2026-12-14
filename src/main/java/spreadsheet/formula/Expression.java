package spreadsheet.formula;

import java.util.List;

public interface Expression extends Argument {

    double evaluate(CellValues cells);

    @Override
    default List<Double> values(CellValues cells) {
        return List.of(evaluate(cells));
    }
}