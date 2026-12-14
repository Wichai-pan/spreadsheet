package spreadsheet.formula;

import java.util.HashMap;
import java.util.Map;

public class Functions {
    private static final Map<String, Function> FUNCTIONS = new HashMap<>();

    static {
        Function sum = values -> {
            double total = 0;
            for (double v : values) {
                total += v;
            }
            return total;
        };
        Function average = values -> sum.apply(values) / values.size();

        FUNCTIONS.put("SUM", sum);
        FUNCTIONS.put("SUMA", sum);
        FUNCTIONS.put("AVERAGE", average);
        FUNCTIONS.put("PROMEDIO", average);
        FUNCTIONS.put("MIN", values -> values.stream().mapToDouble(v -> v).min().getAsDouble());
        FUNCTIONS.put("MAX", values -> values.stream().mapToDouble(v -> v).max().getAsDouble());
    }

    public static Function get(String name) {
        Function function = FUNCTIONS.get(name);
        if (function == null) {
            throw new FormulaException("Unknown function: " + name);
        }
        return function;
    }
}