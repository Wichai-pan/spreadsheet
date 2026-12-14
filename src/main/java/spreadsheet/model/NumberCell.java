package spreadsheet.model;

import java.math.BigDecimal;

public class NumberCell extends Cell {
    private final double value;

    public NumberCell(double value) {
        this.value = value;
    }

    @Override
    public String getContent() {
        return format(value);
    }

    @Override
    public String getValueText() {
        return format(value);
    }

    @Override
    public double getNumber() {
        return value;
    }

    // 7.0 -> "7", 0.5 -> "0.5", 1e7 -> "10000000" (never "1.0E7")
    public static String format(double value) {
        if (value == 0) {
            return "0";
        }
        return BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
    }
}