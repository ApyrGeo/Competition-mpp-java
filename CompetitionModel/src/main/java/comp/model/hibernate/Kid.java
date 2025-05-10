package comp.model.hibernate;

import comp.model.Entity;
import jakarta.persistence.*;


@jakarta.persistence.Entity
@Table (name = "Kids")
public class Kid extends Entity<Integer> {
    private Integer id;
    private String Name, CNP;

    public Kid(){
        id=0;
        Name=CNP="default";
    }
    public Kid(String name, String cnp){
        Name=name;
        CNP=cnp;
    }
    @Column(name = "name")
    public String getName() {
        return Name;
    }
    public void setName(String name) {
        Name = name;
    }
    @Column(name = "CNP")
    public String getCNP() {
        return CNP;
    }
    public void setCNP(String cnp) {
        CNP = cnp;
    }
    @Override
    public void setId(Integer id) {
        this.id=id;
    }
    @Override
    @Id
    @GeneratedValue(generator = "increment")
    public Integer getId() {
        return id;
    }
}
