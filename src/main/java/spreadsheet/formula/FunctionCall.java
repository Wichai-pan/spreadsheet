package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class FunctionCall implements Expression {
    private final Function function;
    private final List<Argument> arguments;

    public FunctionCall(Function function, List<Argument> arguments) {
        this.function = function;
        this.arguments = arguments;
    }

    @Override
    public double evaluate(CellValues cells) {
        List<Double> values = new ArrayList<>();
        for (Argument argument : arguments) {
            values.addAll(argument.values(cells));
        }
        return function.apply(values);
    }

    @Override
    public void collectReferences(Set<Coordinate> references) {
        for (Argument argument : arguments) {
            argument.collectReferences(references);
        }
    }
}