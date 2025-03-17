package mpp.repository;

import mpp.domain.AgeGroup;
import mpp.domain.ChallengeLength;
import mpp.domain.Pair;
import mpp.domain.Registration;

public interface RegistrationRepository extends Repository<Pair<Integer,Integer>, Registration> {
    Iterable<Registration> getRegistrationsByKidName(String name);
    Iterable<Registration> getRegistrationsByChallengeLength(ChallengeLength length);
    Iterable<Registration> getRegistrationsByAgeGroup(AgeGroup ageGroup);
}
