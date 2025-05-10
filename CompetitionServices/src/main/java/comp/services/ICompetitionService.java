package comp.services;

import comp.model.Challenge;
import comp.model.Registration;
import comp.model.hibernate.Kid;
import comp.model.hibernate.User;

import java.util.List;
import java.util.Map;


public interface ICompetitionService {
    List<Challenge> getChallenges();
    Map<String, Long> getRegistrationCounts();
    Kid getKid(String name, String cnp);
    void addKid(Kid kid);
    void addRegistration(Registration registration);
    Integer getNrRegistrations(Kid k);
    List<Registration> getRegistrations(String s, String ag);
    User login(User user, ICompetitionObserver client);
    void logout(User user, ICompetitionObserver client);
}
