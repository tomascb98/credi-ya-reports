package co.com.crediya.model.exceptions;

public class InvalidCreditsDataException extends RuntimeException {
    public InvalidCreditsDataException(String message) {
        super(message);
    }
    
    public InvalidCreditsDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
