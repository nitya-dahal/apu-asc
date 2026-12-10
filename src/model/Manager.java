package model;

public class Manager extends User {

    private String department;

    public Manager(String userID, String name, String username, String password, String department, boolean mustChangePassword) {
        super(userID, name, username, password, "Manager", mustChangePassword);
        this.department = department;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    @Override
    public String getDashboardTitle() {
        return "Manager Dashboard";
    }

    @Override
    public String toFileString() {
        return getUserID() + "|" + getName() + "|" + getUsername() + "|" + getPassword() + "|" + getRole() + "|" + department + "|" + isMustChangePassword();
    }
}