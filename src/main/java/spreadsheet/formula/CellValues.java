package spreadsheet.formula;

import spreadsheet.model.Coordinate;

public interface CellValues {

    double numberAt(Coordinate coordinate);
}