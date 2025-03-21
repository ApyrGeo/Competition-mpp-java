package mpp.service;

import mpp.domain.Challenge;
import mpp.domain.Kid;
import mpp.domain.Registration;
import mpp.repository.DB.KidDBRepository;
import mpp.repository.DB.RegistrationDBRepository;
import mpp.repository.DB.ChallengeDBRepository;
import mpp.utils.exceptions.NoKidFoundException;
import mpp.utils.exceptions.ServiceException;

import java.util.Map;
import java.util.Properties;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CompetitionService {
    private KidDBRepository kidDBRepository;
    private ChallengeDBRepository competitionDBRepository;
    private RegistrationDBRepository registrationDBRepository;

    public CompetitionService(Properties dbprop) {
        competitionDBRepository = new ChallengeDBRepository(dbprop);
        registrationDBRepository = new RegistrationDBRepository(dbprop);
        kidDBRepository = new KidDBRepository(dbprop);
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
        Kid k = new Kid(name, cnp);
        kidDBRepository.add(k);
    }

    public void addRegistration(Kid kid, Challenge challenge) {
        registrationDBRepository.add(new Registration(challenge, kid));
    }

    public Integer getNrRegistrations(Kid k) {
        return (int) StreamSupport.stream(registrationDBRepository.getRegistrationsByKid(k).spliterator(), false)
                .count();

    }
}
