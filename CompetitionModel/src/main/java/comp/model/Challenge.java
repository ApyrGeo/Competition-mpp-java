package comp.model;

public class Challenge extends Entity<Integer> {

    private AgeGroup AgeGroup;
    private ChallengeLength ChallengeLength;

    public Challenge() {}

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

    public void setAgeGroup(AgeGroup ageGroup) {
        this.AgeGroup = ageGroup;
    }

    public void setChallengeLength(ChallengeLength challengeLength) {
        this.ChallengeLength = challengeLength;
    }

    public void setAgeGroup(String ageGroup) {
        this.AgeGroup = comp.model.AgeGroup.valueOf(ageGroup);
    }

    public void setChallengeLength(String challengeLength) {
        this.ChallengeLength = comp.model.ChallengeLength.valueOf(challengeLength);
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
