package model;

public class Citizen extends Person {
    public Citizen(String username, String name) {
        super(username, name);
    }

    @Override
    public String getRole() {
        return "Citizen";
    }

    @Override
    public String toString() {
        return name + " (Citizen)";
    }
}
