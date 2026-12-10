package model;

public class Feedback {

    private String feedbackID;
    private String appointmentID;
    private String technicianID;
    private String message;

    public Feedback(String feedbackID, String appointmentID, String technicianID, String message) {
        this.feedbackID = feedbackID;
        this.appointmentID = appointmentID;
        this.technicianID = technicianID;
        this.message = message;
    }

    public String getFeedbackID() {
        return feedbackID;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public String getTechnicianID() {
        return technicianID;
    }

    public String getMessage() {
        return message;
    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public void setTechnicianID(String technicianID) {
        this.technicianID = technicianID;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String toFileString() {
        return feedbackID + "|" + appointmentID + "|" + technicianID + "|" + message;
    }

    @Override
    public String toString() {
        return "Feedback ID: " + feedbackID +
               " | Appointment ID: " + appointmentID +
               " | Technician ID: " + technicianID +
               " | Message: " + message;
    }
}