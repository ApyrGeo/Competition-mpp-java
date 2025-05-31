package comp.rest.websockets.notification;

import comp.model.Challenge;

public interface CompetitionNotificationService {
    void challengeAdded(Challenge challenge);
    void challengeUpdated(Challenge challenge);
    void challengeDeleted(Challenge challenge);
}
