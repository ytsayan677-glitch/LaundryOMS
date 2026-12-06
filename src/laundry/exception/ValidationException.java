package laundry.exception;

/** Thrown when user supplied data fails validation. */
public class ValidationException extends LaundryException {
    public ValidationException(String message) {
        super(message);
    }
}
