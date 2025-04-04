package comp.services;

import comp.model.Registration;

public interface ICompetitionObserver {
    void addedRegistration(Registration registration);
}
