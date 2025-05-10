package comp.persistance;

import comp.model.*;
import comp.model.hibernate.Kid;

public interface RegistrationRepository extends Repository<Pair<Integer,Integer>, Registration> {
    Iterable<Registration> getRegistrationsByKid(Kid k);
    Iterable<Registration> getRegistrationsByChallengeLength(ChallengeLength length);
    Iterable<Registration> getRegistrationsByAgeGroup(AgeGroup ageGroup);
    Iterable<Registration> getRegistrationsLikeKidName(String name);
    Iterable<Registration> getRegistrationsByAgeGroupAndLikeName(String name, AgeGroup ageGroup);

}
