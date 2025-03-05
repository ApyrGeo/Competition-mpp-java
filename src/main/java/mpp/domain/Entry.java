package mpp.domain;

public class Entry{
    private Challenge challenge;
    private Kid kid;

    public Entry(Challenge challenge, Kid kid) {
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
