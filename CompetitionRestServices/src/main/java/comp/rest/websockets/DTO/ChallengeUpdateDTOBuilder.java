package comp.rest.websockets.DTO;

import comp.model.Challenge;

public class ChallengeUpdateDTOBuilder {
    private Challenge challenge;
    private ChallengeUpdateType type;

    public ChallengeUpdateDTOBuilder setChallenge(Challenge challenge) {
        this.challenge = challenge;
        return this;
    }

    public ChallengeUpdateDTOBuilder setUpdateType(ChallengeUpdateType updateType) {
        this.type = updateType;
        return this;
    }

    public ChallengeUpdateDTO build() {
        ChallengeUpdateDTO dto = new ChallengeUpdateDTO();
        dto.setChallenge(challenge);
        dto.setUpdateType(type);
        return dto;
    }
}
