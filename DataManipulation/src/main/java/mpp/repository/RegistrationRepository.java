package mpp.repository;

import mpp.domain.*;

public interface RegistrationRepository extends Repository<Pair<Integer,Integer>, Registration> {
    Iterable<Registration> getRegistrationsByKid(Kid k);
    Iterable<Registration> getRegistrationsByChallengeLength(ChallengeLength length);
    Iterable<Registration> getRegistrationsByAgeGroup(AgeGroup ageGroup);
    Iterable<Registration> getRegistrationsLikeKidName(String name);
}
