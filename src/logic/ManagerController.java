package logic;

import model.*;
import util.FileManager;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Random;

public class ManagerController {

	//****************************************************
	//                    Managing Staff 
	//****************************************************

	// Adding New Staff
	
    public static void addStaff(String name, String username, String password, String role, String extraField) {
        name       = capitalise(name);
        extraField = capitalise(extraField);
    	String newID = generateStaffID(role);
        User newUser = null;

        switch (role) {
            case "Manager":
                newUser = new Manager(newID, name, username, password, extraField, false);
                break;
            case "Counter Staff":
                newUser = new CounterStaff(newID, name, username, password, extraField, false);
                break;
            case "Technician":
                newUser = new Technician(newID, name, username, password, extraField, false);
                break;
        }

        if (newUser != null) {
            FileManager.saveUser(newUser);
        }
    }

    // Deleting Staff
    
    public static boolean deleteStaff(String userID) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        boolean found = false;

        ArrayList<User> updated = new ArrayList<>();
        for (User u : allUsers) {
            if (u.getUserID().equals(userID)) {
                found = true;
            } else {
                updated.add(u);
            }
        }

        if (found) {
            FileManager.updateAllUsers(updated);
        }

        return found;
    }
    
    // Updating Staff info
    
    public static boolean updateStaff(String userID, String newName, String newUsername,
                                       String newPassword, String newExtraField) {
        newName       = capitalise(newName);
        newExtraField = capitalise(newExtraField);
        
        ArrayList<User> allUsers = FileManager.loadUsers();
        boolean found = false;

        for (User u : allUsers) {
            if (u.getUserID().equals(userID)) {
                u.setName(newName);
                u.setUsername(newUsername);
                u.setPassword(newPassword);

                if (u instanceof Manager) {
                    ((Manager) u).setDepartment(newExtraField);
                } else if (u instanceof CounterStaff) {
                    ((CounterStaff) u).setPhoneNumber(newExtraField);
                } else if (u instanceof Technician) {
                    ((Technician) u).setSpecialty(newExtraField);
                }

                found = true;
            }
        }

        if (found) {
            FileManager.updateAllUsers(allUsers);
        }

        return found;
    }

    // Shows all staff
    
    public static ArrayList<User> getAllStaff() {
        ArrayList<User> allUsers = FileManager.loadUsers();
        ArrayList<User> staff = new ArrayList<>();

        for (User u : allUsers) {
            if (!u.getRole().equals("Customer")) {
                staff.add(u);
            }
        }

        return staff;
    }

    public static ArrayList<User> getStaffByRole(String role) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        ArrayList<User> result = new ArrayList<>();

        for (User u : allUsers) {
            if (u.getRole().equals(role)) {
                result.add(u);
            }
        }

        return result;
    }
    
    // Searching Staff by Name
    
    public static ArrayList<User> searchStaffByName(String keyword) {
        ArrayList<User> allStaff = getAllStaff();
        ArrayList<User> result = new ArrayList<>();

        for (User u : allStaff) {
            if (u.getName().toLowerCase().contains(keyword.toLowerCase())) {
                result.add(u);
            }
        }

        return result;
    }

    public static boolean isUsernameTaken(String username, String excludeUserID) {
        ArrayList<User> allUsers = FileManager.loadUsers();

        for (User u : allUsers) {
            boolean sameUsername = u.getUsername().equalsIgnoreCase(username);
            boolean isSelf = excludeUserID != null && u.getUserID().equals(excludeUserID);
            if (sameUsername && !isSelf) {
                return true;
            }
        }

        return false;
    }

	//****************************************************
	//                    Password Reset 
	//****************************************************
    
    public static String resetStaffPassword(String userID) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        String tempPassword = generateTempPassword();

        boolean found = false;
        for (User u : allUsers) {
            if (u.getUserID().equals(userID)) {
                u.setPassword(tempPassword);
                u.setMustChangePassword(true);
                found = true;
            }
        }

        if (found) {
            FileManager.updateAllUsers(allUsers);
            return tempPassword;
        }

        return null;
    }

    public static boolean clearPasswordChangeFlag(String userID, String newPassword) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        boolean found = false;

        for (User u : allUsers) {
            if (u.getUserID().equals(userID)) {
                u.setPassword(newPassword);
                u.setMustChangePassword(false);
                found = true;
            }
        }

        if (found) {
            FileManager.updateAllUsers(allUsers);
        }

        return found;
    }

	//****************************************************
	//                    Service Pricing 
	//****************************************************
    
    // Save new prices for Normal and Major service 

    public static void setServicePrices(double normalPrice, double majorPrice) {
        ServicePricing pricing = new ServicePricing(normalPrice, majorPrice);
        FileManager.saveServicePricing(pricing);
    }

    // Save new prices for Normal and Major service 
    
    public static ServicePricing getServicePrices() {
        return FileManager.loadServicePricing();
    }

	//****************************************************
	//                    Feedback and Comments 
	//****************************************************
    
    // Load all feedbacks  

    public static ArrayList<Feedback> getAllFeedbacks() {
        ArrayList<String> lines = FileManager.readAllLines(FileManager.FEEDBACK_FILE);
        ArrayList<Feedback> feedbacks = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 4) {
                feedbacks.add(new Feedback(parts[0], parts[1], parts[2], parts[3]));
            }
        }

        return feedbacks;
    }

    // Load all comments 

    public static ArrayList<Comment> getAllComments() {
        ArrayList<String> lines = FileManager.readAllLines(FileManager.COMMENTS_FILE);
        ArrayList<Comment> comments = new ArrayList<>();

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");
            if (parts.length >= 6) {
                int rating = 0;
                if (parts.length >= 7) {
                    try { rating = Integer.parseInt(parts[6]); } catch (NumberFormatException e) {}
                }
                comments.add(new Comment(parts[0], parts[1], parts[2], parts[3], parts[4], parts[5], rating));
            }
        }

        return comments;
    }

	//****************************************************
	//                    Reports 
	//****************************************************
    
    //Generate a report
    
    public static String generateReport() {
        HashMap<String, Object> stats = getDashboardStats();

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         APU-ASC MANAGEMENT REPORT      \n");
        sb.append("========================================\n\n");

        sb.append("--- STAFF SUMMARY ---\n");
        sb.append("Managers      : ").append(stats.get("managerCount")).append("\n");
        sb.append("Counter Staff : ").append(stats.get("staffCount")).append("\n");
        sb.append("Technicians   : ").append(stats.get("techCount")).append("\n");
        sb.append("Customers     : ").append(stats.get("customerCount")).append("\n\n");

        sb.append("--- APPOINTMENT SUMMARY ---\n");
        sb.append("Total         : ").append(stats.get("totalAppts")).append("\n");
        sb.append("Completed     : ").append(stats.get("completedAppts")).append("\n");
        sb.append("Pending       : ").append(stats.get("pendingAppts")).append("\n");
        sb.append("Normal Service: ").append(stats.get("normalService")).append("\n");
        sb.append("Major Service : ").append(stats.get("majorService")).append("\n\n");

        sb.append("--- PAYMENT SUMMARY ---\n");
        sb.append("Total Payments: ").append(stats.get("totalPayments")).append("\n");
        sb.append(String.format("Total Revenue : RM%.2f%n%n", (double) stats.get("totalRevenue")));

        sb.append("--- FEEDBACK & COMMENTS ---\n");
        sb.append("Feedbacks     : ").append(stats.get("feedbackCount")).append("\n");
        sb.append("Comments      : ").append(stats.get("commentCount")).append("\n");
        sb.append("========================================\n");

        return sb.toString();
    }

    //Export the report as a .txt file
    
    public static boolean exportReportToFile() {
        String report = generateReport();
        String filePath = "data/report_export.txt";

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, false))) {
            writer.write(report);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    //Hashmap of important statistics for the dashboard and report

    public static HashMap<String, Object> getDashboardStats() {
        HashMap<String, Object> stats = new HashMap<>();

        ArrayList<User> allUsers = FileManager.loadUsers();
        int managerCount = 0, staffCount = 0, techCount = 0, customerCount = 0;

        for (User u : allUsers) {
            switch (u.getRole()) {
                case "Manager":       managerCount++;  break;
                case "Counter Staff": staffCount++;    break;
                case "Technician":    techCount++;     break;
                case "Customer":      customerCount++; break;
            }
        }

        stats.put("managerCount",  managerCount);
        stats.put("staffCount",    staffCount);
        stats.put("techCount",     techCount);
        stats.put("customerCount", customerCount);

        ArrayList<String> apptLines = FileManager.readAllLines(FileManager.APPOINTMENTS_FILE);
        int totalAppts = 0, completedAppts = 0, pendingAppts = 0, normalService = 0, majorService = 0;

        for (String line : apptLines) {
            if (line.trim().isEmpty()) continue;
            totalAppts++;
            String[] parts = line.split("\\|");
            if (parts.length >= 8) {
                if (parts[7].equalsIgnoreCase("Completed")) completedAppts++;
                else pendingAppts++;
                if (parts[4].equalsIgnoreCase("Normal Service")) normalService++;
                else if (parts[4].equalsIgnoreCase("Major Service")) majorService++;
            }
        }

        stats.put("totalAppts",     totalAppts);
        stats.put("completedAppts", completedAppts);
        stats.put("pendingAppts",   pendingAppts);
        stats.put("normalService",  normalService);
        stats.put("majorService",   majorService);

        ArrayList<String> paymentLines = FileManager.readAllLines(FileManager.PAYMENTS_FILE);
        double totalRevenue = 0.0;
        int totalPayments = 0;

        for (String line : paymentLines) {
            if (line.trim().isEmpty()) continue;
            totalPayments++;
            String[] parts = line.split("\\|");
            if (parts.length >= 3) {
                try {
                    totalRevenue += Double.parseDouble(parts[2]);
                } catch (NumberFormatException e) {
                }
            }
        }

        stats.put("totalPayments", totalPayments);
        stats.put("totalRevenue",  totalRevenue);

        stats.put("feedbackCount", countNonEmptyLines(FileManager.FEEDBACK_FILE));
        stats.put("commentCount",  countNonEmptyLines(FileManager.COMMENTS_FILE));

        return stats;
    }

	//****************************************************
	//                    Input Validation 
	//****************************************************
    
    public static boolean isValidStaffInput(String name, String username,
                                             String password, String extraField) {
        return isNotEmpty(name) && isNotEmpty(username)
            && isNotEmpty(password) && isNotEmpty(extraField);
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().length() < 6) return false;
        if (!password.matches(".*[A-Z].*")) return false;
        if (!password.matches(".*[0-9].*")) return false;
        return true;
    }

    public static String getPasswordRequirements() {
        return "Password must be at least 6 characters, contain one uppercase letter and one number.";
    }

    public static boolean isValidPrice(double price) {
        return price > 0;
    }

    public static boolean isValidPrices(double normalPrice, double majorPrice) {
        return isValidPrice(normalPrice) && isValidPrice(majorPrice);
    }

    public static boolean isMajorPriceHigher(double normalPrice, double majorPrice) {
        return majorPrice > normalPrice;
    }
    
	//****************************************************
	//                    Private Helpers 
	//****************************************************
    
    //Auto-generate a unique ID based on role
    
    private static String generateStaffID(String role) {
        ArrayList<User> allUsers = FileManager.loadUsers();
        String prefix;

        switch (role) {
            case "Manager":       prefix = "M";  break;
            case "Counter Staff": prefix = "CS"; break;
            case "Technician":    prefix = "T";  break;
            default:              prefix = "U";  break;
        }

        int count = 0;
        for (User u : allUsers) {
            if (u.getRole().equals(role)) count++;
        }

        return String.format("%s%03d", prefix, count + 1);
    }
    
    //Generate a random password for reset password
    
    private static String generateTempPassword() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();

        for (int i = 0; i < 2; i++) {
            sb.append((char) ('A' + random.nextInt(26)));
        }

        for (int i = 0; i < 4; i++) {
            sb.append(random.nextInt(10));
        }

        return sb.toString();
    }

    private static int countNonEmptyLines(String filePath) {
        ArrayList<String> lines = FileManager.readAllLines(filePath);
        int count = 0;
        for (String line : lines) {
            if (!line.trim().isEmpty()) count++;
        }
        return count;
    }

    private static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }
    
    //Capitalise the first letter of each word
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