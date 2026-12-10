package logic;

import model.*;
import util.FileManager;

import java.util.ArrayList;
import java.util.HashMap;

public class TechnicianController {

    // =========================================================
    // PROFILE
    // =========================================================

    public static boolean updateProfile(String techID, String newName,
                                        String newUsername, String newPassword,
                                        String newSpecialty) {
        newName      = capitalise(newName);
        newSpecialty = capitalise(newSpecialty);

        if (newName == null || newName.isEmpty()
                || newUsername == null || newUsername.isEmpty()
                || newPassword == null || newPassword.isEmpty()
                || newSpecialty == null || newSpecialty.isEmpty()) {
            return false;
        }

        ArrayList<User> allUsers = FileManager.loadUsers();
        boolean found = false;

        for (User u : allUsers) {
            if (u.getUserID().equals(techID) && u instanceof Technician) {
                u.setName(newName);
                u.setUsername(newUsername);
                u.setPassword(newPassword);
                ((Technician) u).setSpecialty(newSpecialty);
                found = true;
            }
        }

        if (found) FileManager.updateAllUsers(allUsers);
        return found;
    }

    public static boolean isUsernameTaken(String username, String excludeUserID) {
        for (User u : FileManager.loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)
                    && !u.getUserID().equals(excludeUserID)) return true;
        }
        return false;
    }

    // =========================================================
    // APPOINTMENTS
    // =========================================================

    /** All appointments assigned to this technician. */
    public static ArrayList<Appointment> getAppointmentsByTechnician(String techID) {
        ArrayList<Appointment> result = new ArrayList<>();
        for (String line : FileManager.readAllLines(FileManager.APPOINTMENTS_FILE)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split("\\|");
            if (p.length >= 8 && p[3].trim().equals(techID)) {
                result.add(new Appointment(
                    p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                    p[4].trim(), p[5].trim(), p[6].trim(), p[7].trim()
                ));
            }
        }
        return result;
    }

    /** Mark an appointment as Completed. Returns false if not found or already completed. */
    public static boolean markCompleted(String appointmentID) {
        ArrayList<Appointment> all = loadAllAppointments();
        boolean found = false;

        for (Appointment a : all) {
            if (a.getAppointmentID().equals(appointmentID)) {
                if (a.getStatus().equalsIgnoreCase("Completed")) return false;
                a.setStatus("Completed");
                found = true;
            }
        }

        if (found) FileManager.updateAllAppointments(all);
        return found;
    }

    /** Single appointment by ID. */
    public static Appointment getAppointmentByID(String appointmentID) {
        for (Appointment a : loadAllAppointments()) {
            if (a.getAppointmentID().equals(appointmentID)) return a;
        }
        return null;
    }

    // =========================================================
    // FEEDBACK
    // =========================================================

    /** Submit feedback for a completed appointment. */
    public static boolean submitFeedback(String appointmentID, String techID, String message) {
        if (message == null || message.trim().isEmpty()) return false;
        if (hasAlreadySubmittedFeedback(appointmentID, techID)) return false;

        String feedbackID = generateFeedbackID();
        Feedback fb = new Feedback(feedbackID, appointmentID, techID, message.trim());
        FileManager.saveFeedback(fb);
        return true;
    }

    /** All feedback submitted by this technician. */
    public static ArrayList<Feedback> getFeedbackByTechnician(String techID) {
        ArrayList<Feedback> result = new ArrayList<>();
        for (String line : FileManager.readAllLines(FileManager.FEEDBACK_FILE)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split("\\|");
            if (p.length >= 4 && p[2].equals(techID)) {
                result.add(new Feedback(p[0], p[1], p[2], p[3]));
            }
        }
        return result;
    }

    /** Check if feedback already submitted for this appointment by this tech. */
    public static boolean hasAlreadySubmittedFeedback(String appointmentID, String techID) {
        for (Feedback f : getFeedbackByTechnician(techID)) {
            if (f.getAppointmentID().equals(appointmentID)) return true;
        }
        return false;
    }

    // =========================================================
    // DASHBOARD STATS  
    // =========================================================

    public static HashMap<String, Object> getDashboardStats(String techID) {
        HashMap<String, Object> stats = new HashMap<>();
        ArrayList<Appointment> appts = getAppointmentsByTechnician(techID);

        int total = appts.size(), completed = 0, pending = 0;
        for (Appointment a : appts) {
            if (a.getStatus().equalsIgnoreCase("Completed")) completed++;
            else pending++;
        }

        stats.put("totalAppts",     total);
        stats.put("completedAppts", completed);
        stats.put("pendingAppts",   pending);
        stats.put("feedbackGiven",  getFeedbackByTechnician(techID).size());
        return stats;
    }

    // =========================================================
    // VALIDATION
    // =========================================================

    public static boolean isValidProfileInput(String name, String username,
                                               String password, String specialty) {
        return isNotEmpty(name) && isNotEmpty(username)
            && isNotEmpty(password) && isNotEmpty(specialty);
    }

    public static boolean isValidPassword(String password) {
        if (password == null || password.trim().length() < 6) return false;
        if (!password.matches(".*[A-Z].*")) return false;
        if (!password.matches(".*[0-9].*")) return false;
        return true;
    }

    public static String getPasswordRequirements() {
        return "Password: min 6 chars, one uppercase letter, one number.";
    }

    public static boolean isValidFeedback(String message) {
        return isNotEmpty(message);
    }

    // =========================================================
    // PRIVATE HELPERS
    // =========================================================

    private static ArrayList<Appointment> loadAllAppointments() {
        ArrayList<Appointment> list = new ArrayList<>();
        for (String line : FileManager.readAllLines(FileManager.APPOINTMENTS_FILE)) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split("\\|");
            if (p.length >= 8)
                list.add(new Appointment(
                    p[0].trim(), p[1].trim(), p[2].trim(), p[3].trim(),
                    p[4].trim(), p[5].trim(), p[6].trim(), p[7].trim()
                ));
        }
        return list;
    }

    private static String generateFeedbackID() {
        int count = 0;
        for (String line : FileManager.readAllLines(FileManager.FEEDBACK_FILE)) {
            if (!line.trim().isEmpty()) count++;
        }
        return String.format("F%03d", count + 1);
    }

    private static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static String capitalise(String input) {
        if (input == null || input.trim().isEmpty()) return input;
        String[] words = input.trim().toLowerCase().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                sb.append(word.substring(1)).append(" ");
            }
        }
        return sb.toString().trim();
    }
}