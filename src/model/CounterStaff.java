package model;

public class CounterStaff extends User {

    private String phoneNumber;

    public CounterStaff(String userID, String name, String username, String password, String phoneNumber, boolean mustChangePassword) {
        super(userID, name, username, password, "Counter Staff", mustChangePassword);
        this.phoneNumber = phoneNumber;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String getDashboardTitle() {
        return "Counter Staff Dashboard";
    }

    @Override
    public String toFileString() {
        return getUserID() + "|" + getName() + "|" + getUsername() + "|" + getPassword() + "|" + getRole() + "|" + phoneNumber + "|" + isMustChangePassword();
    }
}