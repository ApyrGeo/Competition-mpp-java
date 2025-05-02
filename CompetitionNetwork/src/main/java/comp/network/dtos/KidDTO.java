package comp.network.dtos;


import java.io.Serializable;

public class KidDTO implements Serializable {
    private Integer Id;
    private String Name;
    private String CNP;
    public KidDTO(Integer id, String name, String CNP) {
        this.Id = id;
        this.Name = name;
        this.CNP = CNP;
    }
    public Integer getId() {
        return Id;
    }

    public String getName() {
        return Name;
    }

    public String getCNP() {
        return CNP;
    }
}
