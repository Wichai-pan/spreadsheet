package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.List;
import java.util.Set;

public interface Argument {

    List<Double> values(CellValues cells);

    void collectReferences(Set<Coordinate> references);
}