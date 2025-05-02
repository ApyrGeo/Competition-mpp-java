package comp.network.dtos;

import java.io.Serializable;

public class UserDTO implements Serializable {
    private Integer Id;
    private String Username;
    private String Password;

    public UserDTO(Integer id, String username, String password){
        this.Id = id;
        this.Password = password;
        this.Username = username;
    }

    public Integer getId() {
        return Id;
    }

    public String getUsername() {
        return Username;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String s) {
        this.Password = s;
    }
}
