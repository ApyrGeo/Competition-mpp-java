package mpp.domain;

public class Registration {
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
}
