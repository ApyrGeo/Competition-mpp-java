package mpp.repository.DB;

import mpp.domain.AgeGroup;
import mpp.domain.ChallengeLength;
import mpp.domain.Pair;
import mpp.domain.Registration;
import mpp.repository.Repository;

public interface RegistrationRepository extends Repository<Pair<Integer,Integer>, Registration> {
    Iterable<Registration> getRegistrationsByKidName(String name);
    Iterable<Registration> getRegistrationsByChallengeLength(ChallengeLength length);
    Iterable<Registration> getRegistrationsByAgeGroup(AgeGroup ageGroup);
}
