package comp.model;

public class Challenge extends Entity<Integer> {
    private AgeGroup ageGroup;
    private ChallengeLength challengeLength;

    public Challenge(AgeGroup ageGroup, ChallengeLength challengeLength) {
        this.ageGroup = ageGroup;
        this.challengeLength = challengeLength;
    }
    public AgeGroup getAgeGroup() {
        return ageGroup;
    }

    public ChallengeLength getChallengeLength() {
        return challengeLength;
    }

    @Override
    public String toString() {
        return "Challenge{" +
                "id=" + getId() +
                ", ageGroup=" + ageGroup +
                ", challengeLength=" + challengeLength +
                '}';
    }
}
