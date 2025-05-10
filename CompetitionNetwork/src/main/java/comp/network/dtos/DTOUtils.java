package comp.network.dtos;

import comp.model.hibernate.User;
import comp.model.hibernate.Kid;
import comp.model.*;

import java.util.HashMap;
import java.util.Map;

public class DTOUtils {
    public static User getFromDTO(UserDTO userdto){
        Integer id = null;
        if(userdto.getId() != null)
            id = userdto.getId();
        String username = userdto.getUsername();
        String password = userdto.getPassword();
        User u = new User(username, password);
        u.setId(id);
        return u;
    }
    public static UserDTO getDTO(User user){
        Integer id = user.getId();
        String name = user.getUsername();
        String password = user.getPassword();
        return new UserDTO(id, name, password);
    }
    public static RegistrationDTO getDTO(Registration registration){
        Integer kidId = registration.getKid().getId();
        String kidName = registration.getKid().getName();
        String kidCNP = registration.getKid().getCNP();
        Integer challengeId = registration.getChallenge().getId();
        String challengeAgeGroup = String.valueOf(registration.getChallenge().getAgeGroup());
        String challengeLength = String.valueOf(registration.getChallenge().getChallengeLength());

        return new RegistrationDTO(kidId, kidName, kidCNP, challengeId, challengeAgeGroup, challengeLength);
    }

    public static Registration getFromDTO(RegistrationDTO rdto){
        Pair<Integer,Integer> registrationId = new Pair<>(rdto.getKidId(), rdto.getChallengeId());
        Kid kid = new Kid(rdto.getKidCNP(), rdto.getKidName());
        kid.setId(rdto.getKidId());

        Challenge challenge = new Challenge(AgeGroup.valueOf(rdto.getChallengeAgeGroup()), ChallengeLength.valueOf(rdto.getChallengeLength()));
        challenge.setId(rdto.getChallengeId());

        Registration registration = new Registration(challenge, kid);
        registration.setId(registrationId);
        return registration;
    }

    public static Registration[] getFromDTO(RegistrationDTO[] rdtos){
        Registration[] registrations = new Registration[rdtos.length];
        for(int i = 0; i < rdtos.length; i++){
            registrations[i] = getFromDTO(rdtos[i]);
        }
        return registrations;
    }
    public static RegistrationDTO[] getDTO(Registration[] registrations){
        RegistrationDTO[] rdtos = new RegistrationDTO[registrations.length];
        for(int i = 0; i < registrations.length; i++){
            rdtos[i] = getDTO(registrations[i]);
        }
        return rdtos;
    }

    public static Kid getFromDTO(KidDTO kdto){
        Integer id = kdto.getId();
        String name = kdto.getName();
        String cnp = kdto.getCNP();
        Kid k = new Kid(cnp,name);
        k.setId(id);
        return k;
    }

    public static KidDTO getFromDTO(Kid kid){
        Integer id = null;
        if(kid.getId() != null)
            id = kid.getId();
        String name= kid.getName();
        String cnp = kid.getCNP();
        return new KidDTO(id,name,cnp);
    }

    public static ChallengeDTO getFromDTO(Challenge challenge){
        Integer id = challenge.getId();
        String ageGroup = String.valueOf(challenge.getAgeGroup());
        String length = String.valueOf(challenge.getChallengeLength());
        return new ChallengeDTO(id,ageGroup,length);
    }

    public static Challenge getFromDTO(ChallengeDTO cdto){
        Integer id = cdto.getId();
        AgeGroup ageGroup = AgeGroup.valueOf(cdto.getAgeGroup());
        ChallengeLength length = ChallengeLength.valueOf(cdto.getLength());
        Challenge challenge = new Challenge(ageGroup,length);
        challenge.setId(id);
        return challenge;
    }

    public static ChallengeDTO[] getDTO(Challenge[] challenges){
        ChallengeDTO[] rdtos = new ChallengeDTO[challenges.length];
        for(int i = 0; i < challenges.length; i++){
            rdtos[i] = getFromDTO(challenges[i]);
        }
        return rdtos;
    }

    public static Challenge[] getDTO(ChallengeDTO[] rdtos){
        Challenge[] rdto = new Challenge[rdtos.length];
        for(int i = 0; i < rdtos.length; i++){
            rdto[i] = getFromDTO(rdtos[i]);
        }
        return rdto;
    }

    public static CountDTO[] getDTO(Map<String, Long> counts){
        CountDTO[] rdtos = new CountDTO[counts.size()];
        int i = 0;
        for (Map.Entry<String, Long> entry : counts.entrySet()){
            rdtos[i] = new CountDTO(entry.getKey(), entry.getValue());
            i++;
        }
        return rdtos;
    }

    public static Map<String, Long> getFromDTO(CountDTO[] rdtos){
        Map<String, Long> counts = new HashMap<>();
        for(int i = 0; i < rdtos.length; i++){
            counts.put(rdtos[i].getName(), rdtos[i].getCount());
        }
        return counts;
    }
}
