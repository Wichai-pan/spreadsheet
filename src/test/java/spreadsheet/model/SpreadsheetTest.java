package spreadsheet.model;

import org.junit.jupiter.api.Test;
import spreadsheet.formula.FormulaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SpreadsheetTest {
    private final Spreadsheet sheet = new Spreadsheet();

    private void set(String cell, String content) {
        sheet.setContent(Coordinate.parse(cell), content);
    }

    private String value(String cell) {
        return sheet.getValue(Coordinate.parse(cell));
    }

    @Test
    void computesSimpleFormulas() {
        set("A1", "=12*4+5");
        assertEquals("53", value("A1"));
        assertEquals("=12*4+5", sheet.getContent(Coordinate.parse("A1")));
    }

    @Test
    void usesCellReferences() {
        set("A1", "3");
        set("B1", "=A1+1");
        assertEquals("4", value("B1"));
        set("C1", "=Z9+1");
        assertEquals("1", value("C1"));
    }

    @Test
    void propagatesChanges() {
        set("A1", "=C1+C2");
        set("B1", "4");
        set("C3", "=A1+B1");
        set("C1", "1");
        set("C2", "2");
        assertEquals("3", value("A1"));
        assertEquals("7", value("C3"));
        set("C1", "10");
        assertEquals("12", value("A1"));
        assertEquals("16", value("C3"));
        set("C2", "");
        assertEquals("10", value("A1"));
        assertEquals("14", value("C3"));
    }

    @Test
    void rejectsCycles() {
        set("A1", "=B1");
        assertThrows(CircularReferenceException.class, () -> set("B1", "=A1+2"));
        assertEquals("", sheet.getContent(Coordinate.parse("B1")));
        assertThrows(CircularReferenceException.class, () -> set("C1", "=C1"));
        assertThrows(CircularReferenceException.class, () -> set("D1", "=SUM(D1:D3)"));
        set("B1", "5");
        assertEquals("5", value("A1"));
    }

    @Test
    void keepsOldContentOnSyntaxError() {
        set("A1", "1");
        assertThrows(FormulaException.class, () -> set("A1", "=1+"));
        assertEquals("1", value("A1"));
    }

    @Test
    void functionsAndRanges() {
        set("A1", "1");
        set("A2", "5");
        set("B1", "3");
        set("C1", "=MAX(A1:B2)");
        set("C2", "=SUM(A1:B2;10)");
        set("C3", "=AVERAGE(A1:A2)");
        set("C4", "=MIN(A1;B1;100)");
        assertEquals("5", value("C1"));
        assertEquals("19", value("C2"));
        assertEquals("3", value("C3"));
        assertEquals("1", value("C4"));
        set("B2", "7");
        assertEquals("7", value("C1"));
    }

    @Test
    void errorsAreShownAndPropagated() {
        set("A1", "=1/0");
        set("A2", "=A1+1");
        set("B1", "TOTAL");
        set("B2", "=B1*2");
        assertEquals("#ERROR", value("A1"));
        assertEquals("#ERROR", value("A2"));
        assertEquals("#ERROR", value("B2"));
        set("A1", "2");
        assertEquals("3", value("A2"));
    }
}