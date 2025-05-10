package comp.model;

import comp.model.hibernate.Kid;

public class Registration extends Entity<Pair<Integer, Integer>> {
    private Challenge Challenge;
    private Kid Kid;

    public Registration(Challenge challenge, Kid kid) {
        this.Challenge = challenge;
        this.Kid = kid;
    }

    public Challenge getChallenge() {
        return Challenge;
    }

    public Kid getKid() {
        return Kid;
    }

    @Override
    public String toString() {
        return "Registration{" +
                "challenge=" + Challenge +
                ", kid=" + Kid +
                '}';
    }
}
