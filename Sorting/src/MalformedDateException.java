/**
 * Throw if a date is provided incorrectly.
 */
public class MalformedDateException extends Exception {
    public MalformedDateException() {}
    public MalformedDateException(String message) {
        super(message);
    }
}