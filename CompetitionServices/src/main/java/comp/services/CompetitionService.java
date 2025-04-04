package comp.services;


import comp.model.AgeGroup;
import comp.model.Challenge;
import comp.model.Kid;
import comp.model.Registration;
import comp.persistance.ChallengeRepository;
import comp.persistance.KidRepository;
import comp.persistance.RegistrationRepository;
import comp.persistance.UserRepository;
import comp.services.exceptions.NoKidFoundException;
import comp.services.exceptions.NoUserFoundException;
import comp.services.exceptions.ServiceException;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CompetitionService {
    private final KidRepository kidDBRepository;
    private final ChallengeRepository competitionDBRepository;
    private final RegistrationRepository registrationDBRepository;
    private final UserRepository userDBRepository;


    public CompetitionService(KidRepository kr, ChallengeRepository cr, RegistrationRepository rr, UserRepository ur) {
        kidDBRepository = kr;
        userDBRepository = ur;
        competitionDBRepository = cr;
        registrationDBRepository = rr;
    }

    public Iterable<Challenge> getChallenges() {
        Iterable<Challenge> challenges = competitionDBRepository.getAll();
        if (challenges == null)
            throw new ServiceException("No challenges found");

        return challenges;
    }
    public Map<String, Long> getRegistrationCounts() {
        return StreamSupport.stream(registrationDBRepository.getAll().spliterator(), false)
                .collect(Collectors.groupingBy(reg -> reg.getKid().getName(), Collectors.counting()));
    }

    public Kid getKid(String name, String cnp) {
        Kid k = kidDBRepository.findKidByNameAndCNP(name, cnp);
        if (k == null)
            throw new NoKidFoundException("No kid found with name " + name + " and cnp " + cnp);
        return k;
    }

    public void addKid(String name, String cnp) {
        Kid k = new Kid(cnp, name);
        kidDBRepository.add(k);
    }

    public void addRegistration(Kid kid, Challenge challenge) {
        registrationDBRepository.add(new Registration(challenge, kid));
    }

    public Integer getNrRegistrations(Kid k) {
        return (int) StreamSupport.stream(registrationDBRepository.getRegistrationsByKid(k).spliterator(), false)
                .count();

    }

    public List<Registration> getRegistrations(String s) {
        return StreamSupport.stream(registrationDBRepository.getRegistrationsLikeKidName(s).spliterator(), false)
                .collect(Collectors.toList());
    }
    public List<Registration> getRegistrations() {
        return StreamSupport.stream(registrationDBRepository.getAll().spliterator(), false)
                .collect(Collectors.toList());
    }
    public List<Registration> getRegistrations(String s, AgeGroup ag) {
        return StreamSupport.stream(registrationDBRepository.getRegistrationsByAgeGroupAndLikeName(s, ag).spliterator(), false)
                .collect(Collectors.toList());
    }
    public List<Registration> getRegistrations(AgeGroup ag) {
        return StreamSupport.stream(registrationDBRepository.getRegistrationsByAgeGroup(ag).spliterator(), false)
                .collect(Collectors.toList());
    }



    public void validateUser(String username, String password) {
        String hashed = hashPassword(password);
        if (userDBRepository.findByUsernameAndPassword(username, hashed) == null) {
            throw new NoUserFoundException("Invalid username or password");
        }
    }

    private static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");

            byte[] hashedBytes = md.digest(password.getBytes());

            return Base64.getEncoder().encodeToString(hashedBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
}
