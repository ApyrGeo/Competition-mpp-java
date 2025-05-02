package comp.services;

import comp.model.Registration;

import java.util.Map;

public interface ICompetitionObserver {
    void addedRegistration(Registration[] registrations, Map<String, Long> counts);
}
