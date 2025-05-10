package comp.network.jsonprotocol;

import comp.model.Challenge;
import comp.model.hibernate.Kid;
import comp.network.dtos.ChallengeDTO;
import comp.network.dtos.CountDTO;
import comp.network.dtos.RegistrationDTO;
import comp.network.dtos.UserDTO;

import java.io.Serializable;
import java.util.Arrays;

public class Response implements Serializable {
    private Integer Count;
    private ResponseType Type;
    private String ErrorMessage;
    private UserDTO User;
    private RegistrationDTO Registration;
    private RegistrationDTO[] Registrations;
    private ChallengeDTO[] Challenges;
    private Kid Kid;
    private CountDTO[] Counts;

    public Response(){}

    public ResponseType getType() {
        return Type;
    }
    public void setType(ResponseType type) {
        this.Type = type;
    }
    public String getErrorMessage() {
        return ErrorMessage;
    }
    public void setErrorMessage(String errorMessage) {
        this.ErrorMessage = errorMessage;
    }
    public UserDTO getUser() {
        return User;
    }
    public void setUser(UserDTO user) {
        this.User = user;
    }
    public RegistrationDTO getRegistration() {
        return Registration;
    }
    public void setRegistration(RegistrationDTO registration) {
        this.Registration = registration;
    }
    public RegistrationDTO[] getRegistrations() {
        return Registrations;
    }
    public void setRegistrations(RegistrationDTO[] registrations) {
        this.Registrations = registrations;
    }
    public Kid getKid() {
        return Kid;
    }
    public void setKid(Kid k){
        this.Kid = k;
    }
    public Integer getCount() {
        return Count;
    }
    public void setCount(Integer count) {
        this.Count = count;
    }

    @Override
    public String toString() {
        return "Response{" +
                "type=" + Type +
                ", user=" + User +
                ", registration=" + Registration +
                ", registrationss=" + Arrays.toString(Registrations) +
                ", errors=" + ErrorMessage +
                '}';
    }


    public ChallengeDTO[] getChallenges() {
        return Challenges;
    }
    public void setChallenges(ChallengeDTO[] challenges) {
        this.Challenges = challenges;
    }

    public CountDTO[] getCounts() {
        return Counts;
    }
    public void setCounts(CountDTO[] counts) {
        this.Counts = counts;
    }
}
