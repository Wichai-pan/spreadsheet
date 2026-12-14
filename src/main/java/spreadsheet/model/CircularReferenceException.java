package spreadsheet.model;

public class CircularReferenceException extends IllegalArgumentException {

    public CircularReferenceException(String message) {
        super(message);
    }
}