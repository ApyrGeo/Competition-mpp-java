package comp.network.dtos;

import java.io.Serializable;

public class RegistrationDTO implements Serializable {
    private Integer kidId;
    private String kidName;
    private String kidCNP;

    private Integer challengeId;
    private String challengeAgeGroup;
    private String challengeLength;

    public RegistrationDTO(Integer kidId, String kidName, String kidCNP, Integer challengeId, String challengeAgeGroup, String challengeLength){
        this.kidId = kidId;
        this.kidName = kidName;
        this.kidCNP = kidCNP;
        this.challengeId = challengeId;
        this.challengeAgeGroup = challengeAgeGroup;
        this.challengeLength = challengeLength;
    }

    public Integer getKidId() {
        return kidId;
    }

    public String getKidName(){
        return this.kidName;
    }

    public String getKidCNP() {
        return kidCNP;
    }

    public Integer getChallengeId() {
        return challengeId;
    }

    public String getChallengeAgeGroup() {
        return challengeAgeGroup;
    }

    public String getChallengeLength() {
        return challengeLength;
    }


}
