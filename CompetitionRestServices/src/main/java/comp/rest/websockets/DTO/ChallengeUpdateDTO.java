package comp.rest.websockets.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import comp.model.Challenge;

public class ChallengeUpdateDTO {
    private Challenge challenge;
    @JsonProperty("type")
    @JsonSerialize(using = ToStringSerializer.class)
    private ChallengeUpdateType type;

    public Challenge getChallenge() {
        return challenge;
    }
    public void setChallenge(Challenge challenge) {
        this.challenge = challenge;
    }
    public ChallengeUpdateType getUpdateType() {
        return type;
    }
    public void setUpdateType(ChallengeUpdateType updateType) {
        this.type = updateType;
    }
}

