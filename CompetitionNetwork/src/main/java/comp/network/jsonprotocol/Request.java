package comp.network.jsonprotocol;

import comp.network.dtos.KidDTO;
import comp.network.dtos.RegistrationDTO;
import comp.network.dtos.UserDTO;

import java.util.Arrays;

public class Request {
    private RequestType type;
    private UserDTO user;
    private RegistrationDTO registration;
    private RegistrationDTO[] registrations;
    private KidDTO kid;

    public Request(){}
    public RequestType getType() {
        return type;
    }
    public void setType(RequestType type) {
        this.type = type;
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

    public KidDTO getKid(){
        return kid;
    }

    public void setKid(KidDTO kid){
        this.kid = kid;
    }
    @Override
    public String toString() {
        return "Request{" +
                "type=" + type +
                ", user=" + user +
                ", registration=" + registration +
                ", registrations=" + Arrays.toString(registrations) +
                '}';
    }
}
