package comp.network.jsonprotocol;

import comp.network.dtos.KidDTO;
import comp.network.dtos.RegistrationDTO;
import comp.network.dtos.UserDTO;

import java.util.Arrays;

public class Request {
    private RequestType Type;
    private UserDTO User;
    private RegistrationDTO Registration;
    private RegistrationDTO[] Registrations;
    private KidDTO Kid;
    private String Name;
    private String AgeGroup;

    public Request(){}
    public RequestType getType() {
        return Type;
    }
    public void setType(RequestType type) {
        this.Type = type;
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

    public KidDTO getKid(){
        return Kid;
    }

    public void setKid(KidDTO kid){
        this.Kid = kid;
    }


    @Override
    public String toString() {
        return "Request{" +
                "type=" + Type +
                ", user=" + User +
                ", registration=" + Registration +
                ", registrations=" + Arrays.toString(Registrations) +
                ", kid=" + Kid+
                '}';
    }

    public String getName(){
        return Name;
    }
    public void setName(String name) {
        this.Name = name;
    }

    public String getAgeGroup() {
        return AgeGroup;
    }

    public void setAgeGroup(String ageGroup) {
        this.AgeGroup = ageGroup;
    }
}
