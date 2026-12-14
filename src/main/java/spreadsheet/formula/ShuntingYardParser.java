package spreadsheet.formula;

import spreadsheet.model.Coordinate;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;


public class ShuntingYardParser implements FormulaParser {
    private static final String NEGATE = "NEG";
    private static final String FUNCTION_OPEN = "f(";

    private final Deque<Argument> output = new ArrayDeque<>();
    private final Deque<Token> operators = new ArrayDeque<>();
    private final Deque<Integer> argumentCounts = new ArrayDeque<>();

    @Override
    public Expression parse(String formula) {
        output.clear();
        operators.clear();
        argumentCounts.clear();
        List<Token> tokens = Tokenizer.tokenize(formula);
        boolean expectOperand = true;

        for (int i = 0; i < tokens.size(); i++) {
            Token token = tokens.get(i);
            switch (token.getType()) {
                case NUMBER, CELL, RANGE -> {
                    check(expectOperand, "Unexpected " + token.getText());
                    output.push(operand(token));
                    expectOperand = false;
                }
                case FUNCTION -> {
                    check(expectOperand, "Unexpected " + token.getText());
                    operators.push(token);
                }
                case OPEN -> {
                    check(expectOperand, "Unexpected (");
                    boolean afterFunction = i > 0 && tokens.get(i - 1).getType() == Token.Type.FUNCTION;
                    if (afterFunction) {
                        operators.push(new Token(Token.Type.OPEN, FUNCTION_OPEN));
                        argumentCounts.push(1);
                    } else {
                        operators.push(token);
                    }
                }
                case SEPARATOR -> {
                    check(!expectOperand, "Unexpected ;");
                    applyUntilOpen();
                    check(operators.peek().getText().equals(FUNCTION_OPEN), "; outside a function");
                    argumentCounts.push(argumentCounts.pop() + 1);
                    expectOperand = true;
                }
                case CLOSE -> {
                    check(!expectOperand, "Unexpected )");
                    applyUntilOpen();
                    Token open = operators.pop();
                    if (open.getText().equals(FUNCTION_OPEN)) {
                        callFunction(operators.pop().getText(), argumentCounts.pop());
                    }
                }
                case OPERATOR -> {
                    if (expectOperand) {
                        check(token.getText().equals("-") || token.getText().equals("+"), "Unexpected " + token.getText());
                        if (token.getText().equals("-")) {
                            operators.push(new Token(Token.Type.OPERATOR, NEGATE));
                        }
                    } else {
                        while (!operators.isEmpty() && operators.peek().getType() == Token.Type.OPERATOR
                                && precedence(operators.peek()) >= precedence(token)) {
                            apply(operators.pop());
                        }
                        operators.push(token);
                        expectOperand = true;
                    }
                }
            }
        }

        check(!expectOperand, "Incomplete formula");
        while (!operators.isEmpty()) {
            Token token = operators.pop();
            check(token.getType() == Token.Type.OPERATOR, "Missing )");
            apply(token);
        }
        check(output.size() == 1, "Invalid formula");
        return expression(output.pop());
    }

    private Argument operand(Token token) {
        try {
            switch (token.getType()) {
                case NUMBER:
                    return new NumberLiteral(Double.parseDouble(token.getText()));
                case CELL:
                    return new CellReference(Coordinate.parse(token.getText()));
                default:
                    String[] parts = token.getText().split(":");
                    return new Range(Coordinate.parse(parts[0]), Coordinate.parse(parts[1]));
            }
        } catch (IllegalArgumentException e) {
            throw new FormulaException("Invalid " + token.getText());
        }
    }

    private void applyUntilOpen() {
        while (!operators.isEmpty() && operators.peek().getType() != Token.Type.OPEN) {
            apply(operators.pop());
        }
        check(!operators.isEmpty(), "Missing (");
    }

    private void apply(Token operator) {
        if (operator.getText().equals(NEGATE)) {
            output.push(new Negation(popExpression()));
        } else {
            Expression right = popExpression();
            Expression left = popExpression();
            output.push(new BinaryOperation(operator.getText().charAt(0), left, right));
        }
    }

    private void callFunction(String name, int count) {
        Function function = Functions.get(name);
        List<Argument> arguments = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            arguments.add(0, output.pop());
        }
        output.push(new FunctionCall(function, arguments));
    }

    private Expression popExpression() {
        check(!output.isEmpty(), "Invalid formula");
        return expression(output.pop());
    }

    private Expression expression(Argument argument) {
        if (!(argument instanceof Expression)) {
            throw new FormulaException("A range can only be used inside a function");
        }
        return (Expression) argument;
    }

    private int precedence(Token operator) {
        switch (operator.getText()) {
            case NEGATE:
                return 3;
            case "*":
            case "/":
                return 2;
            default:
                return 1;
        }
    }

    private void check(boolean condition, String message) {
        if (!condition) {
            throw new FormulaException(message);
        }
    }
}