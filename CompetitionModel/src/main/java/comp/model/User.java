package comp.model;

public class User extends Entity<Integer> {
    private String Name;
    private String Password;

    public User(String name, String password) {
        this.Name = name;
        this.Password = password;
    }
    public String getName() {
        return Name;
    }
    public String getPassword() {
        return Password;
    }

    @Override
    public String toString() {
        return "User{" +
                "Name='" + Name + '\'' +
                '}';
    }

    public void setPassword(String hashPass) {
        this.Password = hashPass;
    }
}
