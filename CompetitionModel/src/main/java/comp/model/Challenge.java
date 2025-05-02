package comp.model;

public class Challenge extends Entity<Integer> {

    private AgeGroup AgeGroup;
    private ChallengeLength ChallengeLength;

    public Challenge(AgeGroup ageGroup, ChallengeLength challengeLength) {
        this.AgeGroup = ageGroup;
        this.ChallengeLength = challengeLength;
    }
    public AgeGroup getAgeGroup() {
        return AgeGroup;
    }

    public ChallengeLength getChallengeLength() {
        return ChallengeLength;
    }

    @Override
    public String toString() {
        return "Challenge{" +
                "id=" + getId() +
                ", ageGroup=" + AgeGroup +
                ", challengeLength=" + ChallengeLength +
                '}';
    }
}
