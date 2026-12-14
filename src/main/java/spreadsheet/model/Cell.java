package spreadsheet.model;

public abstract class Cell {

    // what the user typed
    public abstract String getContent();

    // what the table shows
    public abstract String getValueText();

    // the value used by formulas
    public abstract double getNumber();
}