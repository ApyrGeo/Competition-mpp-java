package comp.services;

import comp.model.*;

import java.util.List;


public interface ICompetitionService {
    List<Challenge> getChallenges();
    //Map<String, Long> getRegistrationCounts();
    Kid getKid(String name, String cnp);
    void addKid(Kid kid);
    void addRegistration(Registration registration);
    //Integer getNrRegistrations(Kid k);
    //List<Registration> getRegistrations(String s);
    List<Registration> getRegistrations();
    //List<Registration> getRegistrations(String s, AgeGroup ag);
    //List<Registration> getRegistrations(AgeGroup ag);
    User login(User user, ICompetitionObserver client);
    void logout(User user, ICompetitionObserver client);
}
