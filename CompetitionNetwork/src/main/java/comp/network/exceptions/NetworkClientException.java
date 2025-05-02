package comp.network.exceptions;

import comp.services.CompetitionException;

public class NetworkClientException extends CompetitionException {
    public NetworkClientException(String message) {
        super(message);
    }
}
