package model;

public abstract class User {

    private String userID;
    private String name;
    private String username;
    private String password;
    private String role;
    private boolean mustChangePassword;
    
    public User(String userID, String name, String username, String password, String role, boolean mustChangePassword) {
        this.userID = userID;
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
        this.mustChangePassword = mustChangePassword;
    }

    public abstract String getDashboardTitle();

    public String getUserID() {
        return userID;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getRole() {
        return role;
    }
    
    public boolean isMustChangePassword() { 
    	return mustChangePassword;
    	}

    public void setName(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.name = name;
        }
    }

    public void setUsername(String username) {
        if (username != null && !username.trim().isEmpty()) {
            this.username = username;
        }
    }

    public void setPassword(String password) {
        if (password != null && !password.trim().isEmpty()) {
            this.password = password;
        }
    }

    public void setMustChangePassword(boolean mustChangePassword) {
    	this.mustChangePassword = mustChangePassword; }

    public boolean verifyPassword(String inputPassword) {
        return password.equals(inputPassword);
    }

    public String getDisplayName() {
        return getName() + " - " + getRole();
    }

    public String toFileString() {
        return userID + "|" + name + "|" + username + "|" + password + "|" + role;
    }

    @Override
    public String toString() {
        return "ID: " + userID + " | Name: " + name + " | Role: " + role;
    }
}