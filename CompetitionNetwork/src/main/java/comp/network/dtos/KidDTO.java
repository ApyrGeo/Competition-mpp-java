package comp.network.dtos;


import java.io.Serializable;

public class KidDTO implements Serializable {
    private Integer id;
    private String name;
    private String CNP;
    public KidDTO(Integer id, String name, String CNP) {
        this.id = id;
        this.name = name;
        this.CNP = CNP;
    }
    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCNP() {
        return CNP;
    }
}
