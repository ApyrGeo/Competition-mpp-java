package comp.rest.websockets.notification;

import comp.model.Challenge;
import comp.rest.websockets.DTO.ChallengeUpdateDTOBuilder;
import comp.rest.websockets.DTO.ChallengeUpdateType;
import comp.rest.websockets.config.CompetitionWebsocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class CompetitionWebSocketNotification  implements  CompetitionNotificationService{

    private final ChallengeUpdateDTOBuilder challengeUpdateBuilder = new ChallengeUpdateDTOBuilder();
    @Autowired
    private CompetitionWebsocketHandler webSocketHandler;

    public CompetitionWebSocketNotification() {
        System.out.println("Creating CompetitionWebSocketNotification");
    }

    @Override
    public void challengeAdded(Challenge challenge) {
        System.out.println("New challenge added: " + challenge);

        webSocketHandler.sendUsersAll(challengeUpdateBuilder
                .setChallenge(challenge)
                .setUpdateType(ChallengeUpdateType.ADD)
                .build());
    }

    @Override
    public void challengeUpdated(Challenge challenge) {
        System.out.println("Challenge updated: " + challenge);

        webSocketHandler.sendUsersAll(challengeUpdateBuilder
                .setChallenge(challenge)
                .setUpdateType(ChallengeUpdateType.UPDATE)
                .build());
    }

    @Override
    public void challengeDeleted(Challenge challenge) {
        System.out.println("Challenge deleted: " + challenge);

        webSocketHandler.sendUsersAll(challengeUpdateBuilder
                .setChallenge(challenge)
                .setUpdateType(ChallengeUpdateType.DELETE)
                .build());
    }
}
