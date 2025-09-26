package co.com.crediya.model.exceptions;

public class CreditsApprovedNotFoundException extends RuntimeException {
    public CreditsApprovedNotFoundException(String message) {
        super(message);
    }
    
    public CreditsApprovedNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
