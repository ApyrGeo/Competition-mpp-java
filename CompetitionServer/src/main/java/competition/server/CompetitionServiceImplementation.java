package competition.server;

import comp.model.Challenge;
import comp.model.Kid;
import comp.model.Registration;
import comp.model.User;
import comp.persistance.ChallengeRepository;
import comp.persistance.RegistrationRepository;
import comp.persistance.UserRepository;
import comp.services.CompetitionException;
import comp.services.ICompetitionObserver;
import comp.services.ICompetitionService;
import comp.persistance.KidRepository;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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
    public Kid getKid(String name, String CNP){
        Kid k = kidRepository.findKidByNameAndCNP(name, CNP);
        logger.debug("Finding kid with name {} and CNP {}", name, CNP);
        return k;
    }

    @Override
    public void addKid(Kid kid) {
        kidRepository.add(kid);
    }

    @Override
    public void addRegistration(Registration registration) {
        registrationRepository.add(registration);
        notifyAddedRegistration(registration);
    }

    private void notifyAddedRegistration(Registration registration) {
        ExecutorService executor = Executors.newFixedThreadPool(defaultThreadsNo);
        for (ICompetitionObserver loggedClient : loggedClients.values()) {
            executor.execute(() -> {
                try{
                    logger.debug("Trying to notify client {}", loggedClient);
                    loggedClient.addedRegistration(registration);
                } catch (CompetitionException e) {
                    logger.error("Error notifying client {} {}", loggedClient, e);
                }
            });
        }

        executor.shutdown();
    }

    @Override
    public List<Registration> getRegistrations() {
        Iterable<Registration> registrations = registrationRepository.getAll();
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
        User user2 = userRepository.findByUsernameAndPassword(user.getName(), user.getPassword());
        if(user2 != null){
            if(loggedClients.get(user2.getId()) != null)
                throw new CompetitionException("User already logged in");
            loggedClients.put(user2.getId(), client);
            return user2;
        }
        else{
            throw new CompetitionException("Authentication failed");
        }
    }

    @Override
    public void logout(User user, ICompetitionObserver client) throws CompetitionException {
        ICompetitionObserver localClient = loggedClients.remove(user.getId());
        if (localClient == null){
            throw new CompetitionException("User is not logged in");
        }
    }

    private final int defaultThreadsNo = 3;

}
