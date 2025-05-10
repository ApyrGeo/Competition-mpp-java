package competition.server;

import comp.model.hibernate.User;
import comp.model.hibernate.Kid;
import comp.model.*;
import comp.network.exceptions.FailedAuthentificationException;
import comp.network.exceptions.NetworkServerException;
import comp.network.exceptions.NoEntityFoundException;
import comp.persistance.ChallengeRepository;
import comp.persistance.RegistrationRepository;
import comp.persistance.UserRepository;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import comp.persistance.KidRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class CompetitionServiceImplementation implements ICompetitionService {
    private KidRepository kidRepository;
    private UserRepository userRepository;
    private RegistrationRepository registrationRepository;
    private ChallengeRepository challengeRepository;

    private Map<Integer, ICompetitionObserver> loggedClients;
    public static Logger logger = LogManager.getLogger(CompetitionServiceImplementation.class);

    public CompetitionServiceImplementation(UserRepository userRepository, KidRepository kidRepository, RegistrationRepository registrationRepository, ChallengeRepository challengeRepository) {
        this.kidRepository = kidRepository;
        this.registrationRepository = registrationRepository;
        this.challengeRepository = challengeRepository;
        this.userRepository = userRepository;
        loggedClients = new ConcurrentHashMap<>();
    }

    @Override
    public Map<String, Long> getRegistrationCounts(){
        return StreamSupport.stream(registrationRepository.getAll().spliterator(), false)
                .collect(Collectors.groupingBy(reg -> reg.getKid().getName(), Collectors.counting()));
    }

    @Override
    public Kid getKid(String name, String CNP){
        Kid k = kidRepository.findKidByNameAndCNP(name, CNP);
        logger.debug("Finding kid with name {} and CNP {}", name, CNP);
        if (k == null)
            throw new NoEntityFoundException("No kid found");
        return k;
    }

    @Override
    public void addKid(Kid kid) {
        logger.debug("Kid added to database");
        kidRepository.add(kid);
    }

    @Override
    public void addRegistration(Registration registration) {
        registrationRepository.add(registration);
        notifyAddedRegistration(getRegistrations("", "").toArray(new Registration[0]), getRegistrationCounts());
    }

    @Override
    public Integer getNrRegistrations(Kid k){
        return (int) StreamSupport.stream(registrationRepository.getRegistrationsByKid(k).spliterator(), false)
                .count();
    }

    private void notifyAddedRegistration(Registration[] registrations, Map<String, Long> counts) {
        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);
        for (ICompetitionObserver loggedClient : loggedClients.values()) {
            executor.execute(() -> {
                try{
                    logger.debug("Trying to notify client {}", loggedClient);
                    loggedClient.addedRegistration(registrations, counts);
                } catch (CompetitionException e) {
                    logger.error("Error notifying client {} {}", loggedClient, e);
                }
            });
        }

        executor.shutdown();
    }

    @Override
    public List<Registration> getRegistrations(String name, String ageGroup) {
        Iterable<Registration> registrations = null;

        if(Objects.equals(name, "") && Objects.equals(ageGroup, ""))
            registrations = registrationRepository.getAll();
        else if (Objects.equals(name, "") && !Objects.equals(ageGroup, ""))
            registrations = registrationRepository.getRegistrationsByAgeGroup(AgeGroup.valueOf(ageGroup));
        else if (!Objects.equals(name, "") && Objects.equals(ageGroup, ""))
            registrations = registrationRepository.getRegistrationsLikeKidName(name);
        else
            registrations = registrationRepository.getRegistrationsByAgeGroupAndLikeName(name, AgeGroup.valueOf(ageGroup));
        logger.debug("Getting all registrations");
        return (List<Registration>) registrations;
    }

    @Override
    public List<Challenge> getChallenges() {
        Iterable<Challenge> challenges = challengeRepository.getAll();
        logger.debug("Getting all challenges");
        return (List<Challenge>) challenges;
    }

    @Override
    public synchronized User login(User user, ICompetitionObserver client) throws CompetitionException {
        User user2 = userRepository.findByUsernameAndPassword(user.getUsername(), user.getPassword());
        if(user2 != null){
            System.out.println(loggedClients);
            if(loggedClients.get(user2.getId()) != null)
                throw new NetworkServerException("User already logged in");
            loggedClients.put(user2.getId(), client);
            logger.debug("User {} logged in", user2);
            return user2;
        }
        else{
            throw new FailedAuthentificationException("Authentication failed");
        }
    }

    @Override
    public void logout(User user, ICompetitionObserver client) throws CompetitionException {
        ICompetitionObserver localClient = loggedClients.remove(user.getId());
        logger.debug("User {} logged out", user);
        if (localClient == null){
            throw new FailedAuthentificationException("User is not logged in");
        }
    }

    private final int defaultThreadsNo = 3;

}
