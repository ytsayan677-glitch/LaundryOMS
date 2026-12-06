package laundry.exception;

/** Unchecked wrapper for I/O problems in the file based storage layer. */
public class StorageException extends RuntimeException {
    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
