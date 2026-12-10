package model;

public class Appointment {

    private String appointmentID;
    private String customerID;
    private String counterStaffID;
    private String technicianID;
    private String serviceType;
    private String appointmentDate;
    private String appointmentTime;
    private String status;

    public Appointment(String appointmentID, String customerID, String counterStaffID, String technicianID,
                       String serviceType, String appointmentDate, String appointmentTime, String status) {
        this.appointmentID = appointmentID;
        this.customerID = customerID;
        this.counterStaffID = counterStaffID;
        this.technicianID = technicianID;
        this.serviceType = serviceType;
        this.appointmentDate = appointmentDate;
        this.appointmentTime = appointmentTime;
        this.status = status;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getCounterStaffID() {
        return counterStaffID;
    }

    public String getTechnicianID() {
        return technicianID;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getAppointmentDate() {
        return appointmentDate;
    }

    public String getAppointmentTime() {
        return appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public void setCounterStaffID(String counterStaffID) {
        this.counterStaffID = counterStaffID;
    }

    public void setTechnicianID(String technicianID) {
        this.technicianID = technicianID;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public void setAppointmentDate(String appointmentDate) {
        this.appointmentDate = appointmentDate;
    }

    public void setAppointmentTime(String appointmentTime) {
        this.appointmentTime = appointmentTime;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String toFileString() {
        return appointmentID + "|" + customerID + "|" + counterStaffID + "|" + technicianID + "|" +
               serviceType + "|" + appointmentDate + "|" + appointmentTime + "|" + status;
    }

    @Override
    public String toString() {
        return "Appointment ID: " + appointmentID + 
               " | Customer ID: " + customerID +
               " | Technician ID: " + technicianID +
               " | Service: " + serviceType +
               " | Date: " + appointmentDate +
               " | Time: " + appointmentTime +
               " | Status: " + status;
    }
}