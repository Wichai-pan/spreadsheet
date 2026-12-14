package spreadsheet.formula;

import java.util.ArrayList;
import java.util.List;

public class Tokenizer {

    public static List<Token> tokenize(String formula) {
        String text = formula.toUpperCase();
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == ' ') {
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                int start = i;
                while (i < text.length() && (Character.isDigit(text.charAt(i)) || text.charAt(i) == '.')) {
                    i++;
                }
                tokens.add(new Token(Token.Type.NUMBER, text.substring(start, i)));
            } else if (Character.isLetter(c)) {
                int start = i;
                while (i < text.length() && Character.isLetterOrDigit(text.charAt(i))) {
                    i++;
                }
                String word = text.substring(start, i);
                if (i < text.length() && text.charAt(i) == '(') {
                    tokens.add(new Token(Token.Type.FUNCTION, word));
                } else if (i < text.length() && text.charAt(i) == ':') {
                    int second = ++i;
                    while (i < text.length() && Character.isLetterOrDigit(text.charAt(i))) {
                        i++;
                    }
                    tokens.add(new Token(Token.Type.RANGE, word + ":" + text.substring(second, i)));
                } else {
                    tokens.add(new Token(Token.Type.CELL, word));
                }
            } else if ("+-*/".indexOf(c) >= 0) {
                tokens.add(new Token(Token.Type.OPERATOR, String.valueOf(c)));
                i++;
            } else if (c == '(') {
                tokens.add(new Token(Token.Type.OPEN, "("));
                i++;
            } else if (c == ')') {
                tokens.add(new Token(Token.Type.CLOSE, ")"));
                i++;
            } else if (c == ';') {
                tokens.add(new Token(Token.Type.SEPARATOR, ";"));
                i++;
            } else {
                throw new FormulaException("Unexpected character: " + c);
            }
        }
        return tokens;
    }
}