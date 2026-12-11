package exception;

public class InvalidComplaintException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidComplaintException(String message) {
        super(message);
    }
}

