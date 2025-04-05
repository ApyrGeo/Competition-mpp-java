package comp.network.dtos;

import java.io.Serializable;

public class ChallengeDTO implements Serializable {
    private Integer id;
    private String ageGroup;
    private String length;

    public ChallengeDTO(Integer id, String ageGroup, String length) {
        this.id = id;
        this.ageGroup = ageGroup;
        this.length = length;
    }

    public Integer getId() {
        return id;

    }
    public void setId(Integer id) {
        this.id = id;
    }
    public String getAgeGroup() {
        return ageGroup;
    }
    public void setAgeGroup(String ageGroup) {
        this.ageGroup = ageGroup;
    }
    public String getLength() {
        return length;
    }
    public void setLength(String length) {
        this.length = length;
    }
}
