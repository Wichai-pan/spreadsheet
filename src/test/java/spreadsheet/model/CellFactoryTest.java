package spreadsheet.model;

import org.junit.jupiter.api.Test;
import spreadsheet.formula.ShuntingYardParser;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class CellFactoryTest {
    private static final CellFactory FACTORY = new CellFactory(new ShuntingYardParser());
    @Test
    void detectsNumbers() {
        assertInstanceOf(NumberCell.class, FACTORY.create("4"));
        assertInstanceOf(NumberCell.class, FACTORY.create(" -1.5 "));
        assertEquals("7", FACTORY.create("007").getContent());
        assertEquals("0.5", FACTORY.create(".5").getContent());
    }

    @Test
    void detectsFormulas() {
        Cell cell = FACTORY.create("=A1+B1");
        assertInstanceOf(FormulaCell.class, cell);
        assertEquals("=A1+B1", cell.getContent());
    }

    @Test
    void everythingElseIsText() {
        assertInstanceOf(TextCell.class, FACTORY.create("TOTAL"));
        assertInstanceOf(TextCell.class, FACTORY.create("1e3"));
        assertInstanceOf(TextCell.class, FACTORY.create("NaN"));
        assertInstanceOf(TextCell.class, FACTORY.create("1,5"));
    }

    @Test
    void emptyInputClearsTheCell() {
        assertNull(FACTORY.create("   "));
    }
}