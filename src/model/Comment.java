package model;

public class Comment {

    private String commentID;
    private String appointmentID;
    private String customerID;
    private String targetRole;
    private String targetUserID;
    private String message;
    private int rating;

    public Comment(String commentID, String appointmentID, String customerID, String targetRole, String targetUserID, String message, int rating) {
        this.commentID = commentID;
        this.appointmentID = appointmentID;
        this.customerID = customerID;
        this.targetRole = targetRole;
        this.targetUserID = targetUserID;
        this.message = message;
        this.rating = rating;
    }

    public String getCommentID() {
        return commentID;
    }

    public String getAppointmentID() {
        return appointmentID;
    }

    public String getCustomerID() {
        return customerID;
    }

    public String getTargetRole() {
        return targetRole;
    }

    public String getTargetUserID() {
        return targetUserID;
    }

    public String getMessage() {
        return message;
    }

    public int getRating() {
        return rating;
    }

    public void setAppointmentID(String appointmentID) {
        this.appointmentID = appointmentID;
    }

    public void setCustomerID(String customerID) {
        this.customerID = customerID;
    }

    public void setTargetRole(String targetRole) {
        this.targetRole = targetRole;
    }

    public void setTargetUserID(String targetUserID) {
        this.targetUserID = targetUserID;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String toFileString() {
        return commentID + "|" + appointmentID + "|" + customerID + "|" + targetRole + "|" + targetUserID + "|" + message + "|" + rating;
    }

    @Override
    public String toString() {
        return "Comment ID: " + commentID +
               " | Appointment ID: " + appointmentID +
               " | Customer ID: " + customerID +
               " | Target Role: " + targetRole +
               " | Target User ID: " + targetUserID +
               " | Message: " + message +
               " | Rating: " + rating + "/5";
    }
}
