package mpp.domain;

public class Kid extends Entity<Integer> {
    private String CNP;
    private String Name;

    public Kid(String CNP, String Name) {
        this.CNP = CNP;
        this.Name = Name;
    }
    public String getCNP() {
        return CNP;
    }
    public String getName() {
        return Name;
    }

    @Override
    public String toString() {
        return "Kid{" +
                "CNP='" + CNP + '\'' +
                ", Name='" + Name + '\'' +
                '}';
    }
}
