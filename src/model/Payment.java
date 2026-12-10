package model;

public class Payment {

    private String paymentID;
    private String appointmentID;
    private double amount;
    private String paymentDate;

    public Payment(String paymentID, String appointmentID, double amount, String paymentDate) {
        this.paymentID = paymentID;
        this.appointmentID = appointmentID;
        this.amount = amount;
        this.paymentDate = paymentDate;
    }

    public String getPaymentID() {
        return paymentID;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public double getAmount() {
        return amount;
    }

    public String getPaymentDate() {
        return paymentDate;
    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public void setPaymentDate(String paymentDate) {
        this.paymentDate = paymentDate;
    }

    public String toFileString() {
        return paymentID + "|" + appointmentID + "|" + amount + "|" + paymentDate;
    }

    @Override
    public String toString() {
        return "Payment ID: " + paymentID +
               " | Appointment ID: " + appointmentID +
               " | Amount: RM" + amount +
               " | Date: " + paymentDate;
    }
}