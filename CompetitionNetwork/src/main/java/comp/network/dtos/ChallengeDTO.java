package comp.network.dtos;

import java.io.Serializable;

public class ChallengeDTO implements Serializable {
    private Integer Id;
    private String AgeGroup;
    private String Length;

    public ChallengeDTO(Integer id, String ageGroup, String length) {
        this.Id = id;
        this.AgeGroup = ageGroup;
        this.Length = length;
    }

    public Integer getId() {
        return Id;

    }
    public void setId(Integer id) {
        this.Id = id;
    }
    public String getAgeGroup() {
        return AgeGroup;
    }
    public void setAgeGroup(String ageGroup) {
        this.AgeGroup = ageGroup;
    }
    public String getLength() {
        return Length;
    }
    public void setLength(String length) {
        this.Length = length;
    }
}
