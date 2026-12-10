package model;

public class Customer extends User {

    private String carPlateNumber;

    public Customer(String userID, String name, String username, String password, String carPlateNumber, boolean mustChangePassword) {
        super(userID, name, username, password, "Customer", mustChangePassword);
        this.carPlateNumber = carPlateNumber;
    }

    public String getCarPlateNumber() {
        return carPlateNumber;
    }

    public void setCarPlateNumber(String carPlateNumber) {
        this.carPlateNumber = carPlateNumber;
    }

    @Override
    public String getDashboardTitle() {
        return "Customer Dashboard";
    }

    @Override
    public String toFileString() {
        return getUserID() + "|" + getName() + "|" + getUsername() + "|" + getPassword() + "|" + getRole() + "|" + carPlateNumber + "|" + isMustChangePassword();
    }
}