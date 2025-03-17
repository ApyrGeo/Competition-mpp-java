package mpp.repository;

import mpp.domain.AgeGroup;
import mpp.domain.Challenge;
import mpp.domain.ChallengeLength;

public interface ChallengeRepository extends Repository<Integer, Challenge> {
    Iterable<Challenge> findChallengesByChallengeLengthAndAgeGroup(ChallengeLength challengeLength, AgeGroup ageGroup);
    Iterable<Challenge> findChallengesByChallengeLength(ChallengeLength challengeName);
    Iterable<Challenge> findChallengesByAgeGroup(AgeGroup ageGroup);
}
