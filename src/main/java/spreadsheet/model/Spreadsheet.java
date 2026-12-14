package spreadsheet.model;

import spreadsheet.formula.CellValues;
import spreadsheet.formula.ShuntingYardParser;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Spreadsheet implements CellValues {
    private final Map<Coordinate, Cell> cells = new HashMap<>();
    private final CellFactory factory = new CellFactory(new ShuntingYardParser());
    private String fileName;
    private boolean unsavedChanges;

    public void setContent(Coordinate coordinate, String input) {
        Cell cell = factory.create(input);
        if (cell instanceof FormulaCell) {
            checkNoCycle(coordinate, (FormulaCell) cell);
        }
        if (cell == null) {
            cells.remove(coordinate);
        } else {
            cells.put(coordinate, cell);
        }
        unsavedChanges = true;
        recomputeFrom(coordinate);
    }

    public String getContent(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? "" : cell.getContent();
    }

    public String getValue(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? "" : cell.getValueText();
    }

    // Used by formulas. An empty cell counts as 0.
    @Override
    public double numberAt(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);
        return cell == null ? 0 : cell.getNumber();
    }

    // Throws if the new formula at 'target' would reach 'target' again.
    private void checkNoCycle(Coordinate target, FormulaCell formula) {
        List<Coordinate> path = new ArrayList<>();
        path.add(target);
        if (reaches(formula, target, path, new HashSet<>())) {
            throw new CircularReferenceException("Circular reference: " + String.join(" -> ", toText(path)));
        }
    }

    private boolean reaches(FormulaCell formula, Coordinate target, List<Coordinate> path, Set<Coordinate> visited) {
        for (Coordinate reference : formula.getReferences()) {
            path.add(reference);
            if (reference.equals(target)) {
                return true;
            }
            Cell cell = cells.get(reference);
            if (visited.add(reference) && cell instanceof FormulaCell
                    && reaches((FormulaCell) cell, target, path, visited)) {
                return true;
            }
            path.remove(path.size() - 1);
        }
        return false;
    }

    // Recomputes the changed cell and every formula that depends on it, each one after the cells it uses.
    private void recomputeFrom(Coordinate changed) {
        Set<Coordinate> affected = new LinkedHashSet<>();
        collectDependents(changed, affected);
        Set<Coordinate> done = new HashSet<>();
        for (Coordinate coordinate : affected) {
            recompute(coordinate, affected, done);
        }
    }

    private void collectDependents(Coordinate coordinate, Set<Coordinate> affected) {
        if (cells.get(coordinate) instanceof FormulaCell) {
            affected.add(coordinate);
        }
        for (Map.Entry<Coordinate, Cell> entry : cells.entrySet()) {
            if (entry.getValue() instanceof FormulaCell
                    && !affected.contains(entry.getKey())
                    && ((FormulaCell) entry.getValue()).getReferences().contains(coordinate)) {
                collectDependents(entry.getKey(), affected);
            }
        }
    }

    private void recompute(Coordinate coordinate, Set<Coordinate> affected, Set<Coordinate> done) {
        if (!done.add(coordinate)) {
            return;
        }
        FormulaCell formula = (FormulaCell) cells.get(coordinate);
        for (Coordinate reference : formula.getReferences()) {
            if (affected.contains(reference)) {
                recompute(reference, affected, done);
            }
        }
        formula.recompute(this);
    }

    private List<String> toText(List<Coordinate> coordinates) {
        List<String> names = new ArrayList<>();
        for (Coordinate c : coordinates) {
            names.add(c.toString());
        }
        return names;
    }

    public boolean isEmpty() {
        return cells.isEmpty();
    }

    public int getLastRow() {
        int last = 0;
        for (Coordinate c : cells.keySet()) {
            last = Math.max(last, c.getRow());
        }
        return last;
    }

    public int getLastColumn() {
        int last = 0;
        for (Coordinate c : cells.keySet()) {
            last = Math.max(last, c.getColumn());
        }
        return last;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public boolean hasUnsavedChanges() {
        return unsavedChanges;
    }

    public void markSaved() {
        unsavedChanges = false;
    }
}