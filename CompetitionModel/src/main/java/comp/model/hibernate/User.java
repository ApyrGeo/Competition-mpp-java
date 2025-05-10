package comp.model.hibernate;

import jakarta.persistence.*;

@Entity
@Table (name = "Users")
public class User extends comp.model.Entity<Integer> {
    private Integer id;
    private String username, password;

    public User() {
        id = 0;
        username = password = "default";
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }
    @Column (name = "username")
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Column (name = "password")
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    @Override
    @Id
    @GeneratedValue (generator = "increment")
    public Integer getId() {
        return id;
    }

    @Override
    public void setId(Integer id) {
        this.id = id;
    }
}

