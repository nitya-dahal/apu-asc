package logic;

import model.*;
import util.FileManager;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;

public class CustomerController {

    // =========================================================
    // PROFILE
    // =========================================================

     //Update customer's own profile

    public static boolean updateProfile(String customerID, String newName, String newUsername,
                                         String newPassword, String newCarPlate) {
        newName     = capitalise(newName);
        newCarPlate = newCarPlate.toUpperCase().trim();

        ArrayList<User> allUsers = FileManager.loadUsers();
        boolean found = false;

        for (User u : allUsers) {
            if (u.getUserID().equals(customerID)) {
                u.setName(newName);
                u.setUsername(newUsername);
                u.setPassword(newPassword);
                ((Customer) u).setCarPlateNumber(newCarPlate);
                found = true;
            }
        }

        if (found) FileManager.updateAllUsers(allUsers);
        return found;
    }


     //Check if a username is already taken by another user.

    public static boolean isUsernameTaken(String username, String excludeUserID) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        for (User u : allUsers) {
            boolean sameUsername = u.getUsername().equalsIgnoreCase(username);
            boolean isSelf = excludeUserID != null && u.getUserID().equals(excludeUserID);
            if (sameUsername && !isSelf) return true;
        }
        return false;
    }

    // =========================================================
    // SERVICE & PAYMENT HISTORY
    // =========================================================

    //Load all appointments
    
    public static ArrayList<Appointment> getAppointmentsByCustomer(String customerID) {
        ArrayList<String> lines = FileManager.readAllLines(FileManager.APPOINTMENTS_FILE);
        ArrayList<Appointment> result = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 8 && parts[1].equals(customerID)) {
                result.add(new Appointment(
                    parts[0], parts[1], parts[2], parts[3],
                    parts[4], parts[5], parts[6], parts[7]
                ));
            }
        }

        return result;
    }


    //Load all payments
    
    public static ArrayList<Payment> getPaymentsByCustomer(String customerID) {
        ArrayList<Appointment> appts = getAppointmentsByCustomer(customerID);
        ArrayList<String> apptIDs = new ArrayList<>();
        for (Appointment a : appts) apptIDs.add(a.getAppointmentID());

        ArrayList<String> lines = FileManager.readAllLines(FileManager.PAYMENTS_FILE);
        ArrayList<Payment> result = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 4 && apptIDs.contains(parts[1])) {
                try {
                    result.add(new Payment(parts[0], parts[1],
                        Double.parseDouble(parts[2]), parts[3]));
                } catch (NumberFormatException e) {                }
            }
        }

        return result;
    }

     //Calculate total amount spent 

    public static double getTotalSpent(String customerID) {
        ArrayList<Payment> payments = getPaymentsByCustomer(customerID);
        double total = 0.0;
        for (Payment p : payments) total += p.getAmount();
        return total;
    }

     //export service and payment history to a .txt file.
     //Saves to data/history_<customerID>.txt

    public static boolean exportHistoryToFile(String customerID, String customerName) {
        ArrayList<Appointment> appts    = getAppointmentsByCustomer(customerID);
        ArrayList<Payment>     payments = getPaymentsByCustomer(customerID);

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("       APU-ASC SERVICE HISTORY          \n");
        sb.append("========================================\n");
        sb.append("Customer  : ").append(customerName).append("\n");
        sb.append("ID        : ").append(customerID).append("\n");
        sb.append("========================================\n\n");

        sb.append("--- APPOINTMENTS ---\n");
        if (appts.isEmpty()) {
            sb.append("No appointments found.\n");
        } else {
            for (Appointment a : appts) {
                sb.append("ID      : ").append(a.getAppointmentID()).append("\n");
                sb.append("Service : ").append(a.getServiceType()).append("\n");
                sb.append("Date    : ").append(a.getAppointmentDate())
                  .append(" at ").append(a.getAppointmentTime()).append("\n");
                sb.append("Status  : ").append(a.getStatus()).append("\n");
                sb.append("----------------------------------------\n");
            }
        }

        sb.append("\n--- PAYMENTS ---\n");
        if (payments.isEmpty()) {
            sb.append("No payments found.\n");
        } else {
            for (Payment p : payments) {
                sb.append("Payment ID    : ").append(p.getPaymentID()).append("\n");
                sb.append("Appointment ID: ").append(p.getAppointmentID()).append("\n");
                sb.append(String.format("Amount        : RM%.2f%n", p.getAmount()));
                sb.append("Date          : ").append(p.getPaymentDate()).append("\n");
                sb.append("----------------------------------------\n");
            }
            sb.append(String.format("%nTotal Spent   : RM%.2f%n", getTotalSpent(customerID)));
        }

        sb.append("\n========================================\n");

        String filePath = "data/history_" + customerID + ".txt";
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            writer.write(sb.toString());
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =========================================================
    // FEEDBACKS 
    // =========================================================

     //Load feedbacks for appointments belonging to a specific customer.
    
    public static ArrayList<Feedback> getFeedbacksByCustomer(String customerID) {
        ArrayList<Appointment> appts = getAppointmentsByCustomer(customerID);
        ArrayList<String> apptIDs = new ArrayList<>();
        for (Appointment a : appts) apptIDs.add(a.getAppointmentID());

        ArrayList<String> lines = FileManager.readAllLines(FileManager.FEEDBACK_FILE);
        ArrayList<Feedback> result = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 4 && apptIDs.contains(parts[1])) {
                result.add(new Feedback(parts[0], parts[1], parts[2], parts[3]));
            }
        }

        return result;
    }

    // =========================================================
    // COMMENTS 
    // =========================================================

    /**
     * Load all comments written by a specific customer.
     */
    public static ArrayList<Comment> getCommentsByCustomer(String customerID) {
        ArrayList<String> lines = FileManager.readAllLines(FileManager.COMMENTS_FILE);
        ArrayList<Comment> result = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 6 && parts[2].equals(customerID)) {
                int rating = 0;
                if (parts.length >= 7) {
                    try { rating = Integer.parseInt(parts[6]); } catch (NumberFormatException e) {}
                }
                result.add(new Comment(parts[0], parts[1], parts[2],
                    parts[3], parts[4], parts[5], rating));
            }
        }

        return result;
    }

    /**
     * Add a new comment with a star rating for a staff member involved
     * in a specific appointment.
     * Validates that the appointment belongs to this customer.
     * Prevents duplicate comments for same appointment + target.
     */
    public static boolean addComment(String customerID, String appointmentID,
                                      String targetRole, String targetUserID,
                                      String message, int rating) {
        // Validate appointment belongs to this customer
        ArrayList<Appointment> appts = getAppointmentsByCustomer(customerID);
        boolean validAppt = false;
        for (Appointment a : appts) {
            if (a.getAppointmentID().equals(appointmentID)) { validAppt = true; break; }
        }
        if (!validAppt) return false;

        // Prevent duplicate comment for same appointment + target
        ArrayList<Comment> existing = getCommentsByCustomer(customerID);
        for (Comment c : existing) {
            if (c.getAppointmentID().equals(appointmentID)
                    && c.getTargetUserID().equals(targetUserID)) {
                return false; // already commented
            }
        }

        String newID = generateCommentID();
        Comment comment = new Comment(newID, appointmentID, customerID,
            targetRole, targetUserID, capitalise(message), rating);
        FileManager.saveComment(comment);
        return true;
    }

    /**
     * Check if a customer has already commented on a specific appointment + target.
     */
    public static boolean hasAlreadyCommented(String customerID, String appointmentID,
                                               String targetUserID) {
        ArrayList<Comment> existing = getCommentsByCustomer(customerID);
        for (Comment c : existing) {
            if (c.getAppointmentID().equals(appointmentID)
                    && c.getTargetUserID().equals(targetUserID)) {
                return true;
            }
        }
        return false;
    }

    // =========================================================
    // DASHBOARD STATS 
    // =========================================================


    public static HashMap<String, Object> getCustomerDashboardStats(String customerID) {
        HashMap<String, Object> stats = new HashMap<>();

        ArrayList<Appointment> appts = getAppointmentsByCustomer(customerID);
        int total = appts.size(), completed = 0, pending = 0;

        for (Appointment a : appts) {
            if (a.getStatus().equalsIgnoreCase("Completed")) completed++;
            else pending++;
        }

        stats.put("totalAppts",    total);
        stats.put("completedAppts", completed);
        stats.put("pendingAppts",   pending);
        stats.put("totalSpent",     getTotalSpent(customerID));
        stats.put("totalComments",  getCommentsByCustomer(customerID).size());

        return stats;
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    /**
     * Validate profile fields — all must be non-empty.
     */
    public static boolean isValidProfileInput(String name, String username,
                                               String password, String carPlate) {
        return isNotEmpty(name) && isNotEmpty(username)
            && isNotEmpty(password) && isNotEmpty(carPlate);
    }

    /**
     * Validate password strength:
     * - Minimum 6 characters
     * - At least one uppercase letter
     * - At least one number
     */
    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().length() < 6) return false;
        if (!password.matches(".*[A-Z].*")) return false;
        if (!password.matches(".*[0-9].*")) return false;
        return true;
    }

    public static String getPasswordRequirements() {
        return "Password must be at least 6 characters, contain one uppercase letter and one number.";
    }

    /**
     * Validate star rating is between 1 and 5.
     */
    public static boolean isValidRating(int rating) {
        return rating >= 1 && rating <= 5;
    }

    /**
     * Validate comment message is not empty.
     */
    public static boolean isValidComment(String message) {
        return isNotEmpty(message);
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================

     //Generate a unique comment ID: CMT001, CMT002, etc.
    
    private static String generateCommentID() {
        ArrayList<String> lines = FileManager.readAllLines(FileManager.COMMENTS_FILE);
        int count = 0;
        for (String line : lines) {
            if (!line.trim().isEmpty()) count++;
        }
        return String.format("CMT%03d", count + 1);
    }

    private static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    //Capitalise first letter of each word.

    public static String capitalise(String input) {
        if (input == null || input.trim().isEmpty()) return input;
        String[] words = input.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1));
                sb.append(" ");
            }
        }
        return sb.toString().trim();
    }
}
