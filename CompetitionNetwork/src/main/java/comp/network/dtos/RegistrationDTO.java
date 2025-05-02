package comp.network.dtos;

import java.io.Serializable;

public class RegistrationDTO implements Serializable {
    private Integer KidId;
    private String KidName;
    private String KidCNP;

    private Integer ChallengeId;
    private String ChallengeAgeGroup;
    private String ChallengeLength;

    public RegistrationDTO(Integer kidId, String kidName, String kidCNP, Integer challengeId, String challengeAgeGroup, String challengeLength){
        this.KidId = kidId;
        this.KidName = kidName;
        this.KidCNP = kidCNP;
        this.ChallengeId = challengeId;
        this.ChallengeAgeGroup = challengeAgeGroup;
        this.ChallengeLength = challengeLength;
    }

    public Integer getKidId() {
        return KidId;
    }

    public String getKidName(){
        return this.KidName;
    }

    public String getKidCNP() {
        return KidCNP;
    }

    public Integer getChallengeId() {
        return ChallengeId;
    }

    public String getChallengeAgeGroup() {
        return ChallengeAgeGroup;
    }

    public String getChallengeLength() {
        return ChallengeLength;
    }


}
