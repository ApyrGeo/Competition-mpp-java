package comp.network.jsonprotocol;

import comp.model.Challenge;
import comp.model.Kid;
import comp.network.dtos.ChallengeDTO;
import comp.network.dtos.CountDTO;
import comp.network.dtos.RegistrationDTO;
import comp.network.dtos.UserDTO;

import java.io.Serializable;
import java.util.Arrays;

public class Response implements Serializable {
    private Integer count;
    private ResponseType type;
    private String errorMessage;
    private UserDTO user;
    private RegistrationDTO registration;
    private RegistrationDTO[] registrations;
    private ChallengeDTO[] challenges;
    private Kid kid;
    private CountDTO[] counts;

    public Response(){}

    public ResponseType getType() {
        return type;
    }
    public void setType(ResponseType type) {
        this.type = type;
    }
    public String getErrorMessage() {
        return errorMessage;
    }
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    public UserDTO getUser() {
        return user;
    }
    public void setUser(UserDTO user) {
        this.user = user;
    }
    public RegistrationDTO getRegistration() {
        return registration;
    }
    public void setRegistration(RegistrationDTO registration) {
        this.registration = registration;
    }
    public RegistrationDTO[] getRegistrations() {
        return registrations;
    }
    public void setRegistrations(RegistrationDTO[] registrations) {
        this.registrations = registrations;
    }
    public Kid getKid() {
        return kid;
    }
    public void setKid(Kid k){
        this.kid = k;
    }
    public Integer getCount() {
        return count;
    }
    public void setCount(Integer count) {
        this.count = count;
    }

    @Override
    public String toString() {
        return "Response{" +
                "type=" + type +
                ", user=" + user +
                ", registration=" + registration +
                ", registrationss=" + Arrays.toString(registrations) +
                ", errors=" + errorMessage +
                '}';
    }


    public ChallengeDTO[] getChallenges() {
        return challenges;
    }
    public void setChallenges(ChallengeDTO[] challenges) {
        this.challenges = challenges;
    }

    public CountDTO[] getCounts() {
        return counts;
    }
    public void setCounts(CountDTO[] counts) {
        this.counts = counts;
    }
}
