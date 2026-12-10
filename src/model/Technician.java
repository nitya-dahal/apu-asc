package model;

public class Technician extends User {

    private String specialty;

    public Technician(String userID, String name, String username, String password, String specialty, boolean mustChangePassword) {
        super(userID, name, username, password, "Technician", mustChangePassword);
        this.specialty = specialty;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    @Override
    public String getDashboardTitle() {
        return "Technician Dashboard";
    }

    @Override
    public String toFileString() {
        return getUserID() + "|" + getName() + "|" + getUsername() + "|" + getPassword() + "|" + getRole() + "|" + specialty + "|" + isMustChangePassword();
    }
}