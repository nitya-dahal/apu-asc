package model;

public class Receipt {

    private String receiptID;
    private String paymentID;
    private String generatedDate;
    private String appointmentID;
    private String serviceType;
    private double totalAmount;

    public Receipt(String receiptID, String paymentID, String generatedDate,
    		String appointmentID, String serviceType, double totalAmount) {
        this.receiptID = receiptID;
        this.paymentID = paymentID;
        this.generatedDate = generatedDate;
        this.appointmentID = appointmentID;
        this.serviceType = serviceType;
        this.totalAmount = totalAmount;
    }

    public String getReceiptID() {
        return receiptID;
    }

    public String getPaymentID() {
        return paymentID;
    }

    public String getGeneratedDate() {
        return generatedDate;
    }

    public void setPaymentID(String paymentID) {
        this.paymentID = paymentID;
    }

    public void setGeneratedDate(String generatedDate) {
        this.generatedDate = generatedDate;
    }

    public String toFileString() {
        return receiptID + "|" + paymentID + "|" + generatedDate;
    }

    @Override
    public String toString() {
    	return "========================================\n" +
                "            OFFICIAL RECEIPT            \n" +
                "========================================\n" +
                "Receipt ID     : " + receiptID + "\n" +
                "Payment Ref    : " + paymentID + "\n" +
                "Appointment ID : " + appointmentID + "\n" +
                "Date Issued    : " + generatedDate + "\n" +
                "Service Type   : " + serviceType + "\n" +
                "Total Amount   : RM " + String.format("%.2f", totalAmount) + "\n" +
                "========================================\n" +
                "Thank you for choosing APU Auto Service!\n" +
                "========================================\n\n";
       
    }
}