package comp.network.exceptions;

public class ErrorResponseException extends NetworkClientException {
    public ErrorResponseException(String message) {
        super(message);
    }
}
