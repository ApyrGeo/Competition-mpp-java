package comp.model;

public class Registration extends Entity<Pair<Integer, Integer>> {
    private Challenge challenge;
    private Kid kid;

    public Registration(Challenge challenge, Kid kid) {
        this.challenge = challenge;
        this.kid = kid;
    }

    public Challenge getChallenge() {
        return challenge;
    }

    public Kid getKid() {
        return kid;
    }

    @Override
    public String toString() {
        return "Registration{" +
                "challenge=" + challenge +
                ", kid=" + kid +
                '}';
    }
}
