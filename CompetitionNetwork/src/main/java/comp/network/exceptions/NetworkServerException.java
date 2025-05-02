package comp.network.exceptions;

import java.util.concurrent.CompletionException;

public class NetworkServerException extends CompletionException {
    public NetworkServerException(String message) {
        super(message);
    }
}
