package spreadsheet.formula;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShuntingYardParserTest {
    private final FormulaParser parser = new ShuntingYardParser();
    private final CellValues noCells = coordinate -> 0;

    private double eval(String formula) {
        return parser.parse(formula).evaluate(noCells);
    }

    @Test
    void respectsPrecedence() {
        assertEquals(53, eval("12*4+5"));
        assertEquals(17, eval("2+3*5"));
        assertEquals(25, eval("(2+3)*5"));
        assertEquals(2, eval("8/2/2"));
        assertEquals(1, eval("4-2-1"));
    }

    @Test
    void handlesUnaryMinusAndSpaces() {
        assertEquals(-6, eval(" -2 * 3 "));
        assertEquals(-6, eval("2*-3"));
        assertEquals(-3, eval("-(1+2)"));
        assertEquals(1.5, eval("3/2"));
    }

    @Test
    void handlesFunctions() {
        assertEquals(100, eval("MAX(1;2;100)"));
        assertEquals(1, eval("min(3;1;2)"));
        assertEquals(6, eval("SUM(1;2;3)"));
        assertEquals(2, eval("AVERAGE(1;2;3)"));
        assertEquals(6, eval("SUMA(1;PROMEDIO(4;6);0)"));
        assertEquals(21, eval("1+2*(SUM(4;6)/2)*2"));
    }

    @Test
    void rejectsSyntaxErrors() {
        for (String bad : new String[]{"", "1+", "*2", "(1+2", "1+2)", "1 2", "SUM()", "SUM(1;)",
                "FOO(1)", "1;2", "A1:B2", "A1:B2+1", "A0", "1.2.3", "2(3)", "1$"}) {
            assertThrows(FormulaException.class, () -> parser.parse(bad), bad);
        }
    }

    @Test
    void divisionByZeroIsAnEvaluationError() {
        assertThrows(EvaluationException.class, () -> eval("1/0"));
    }
}