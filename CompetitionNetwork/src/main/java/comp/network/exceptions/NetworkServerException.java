package comp.network.exceptions;

import comp.services.CompetitionException;


public class NetworkServerException extends CompetitionException {
    public NetworkServerException(String message) {
        super(message);
    }
}
