package comp.persistance;

import comp.model.AgeGroup;
import comp.model.Challenge;
import comp.model.ChallengeLength;

;


public interface ChallengeRepository extends Repository<Integer, Challenge> {
    Iterable<Challenge> findChallengesByChallengeLengthAndAgeGroup(ChallengeLength challengeLength, AgeGroup ageGroup);
    Iterable<Challenge> findChallengesByChallengeLength(ChallengeLength challengeName);
    Iterable<Challenge> findChallengesByAgeGroup(AgeGroup ageGroup);
}
