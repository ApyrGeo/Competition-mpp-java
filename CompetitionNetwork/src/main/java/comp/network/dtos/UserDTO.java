package comp.network.dtos;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private Integer id;
    private String username;
    private String password;

    public UserDTO(Integer id, String username, String password){
        this.id = id;
        this.password = password;
        this.username = username;
    }

    public Integer getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String s) {
        this.password = s;
    }
}
