package util;

import java.io.*;
import java.util.ArrayList;
import model.*;

public class FileManager {

    public static final String USERS_FILE        = "data/users.txt";
    public static final String APPOINTMENTS_FILE = "data/appointments.txt";
    public static final String PAYMENTS_FILE     = "data/payments.txt";
    public static final String RECEIPTS_FILE     = "data/receipts.txt";
    public static final String FEEDBACK_FILE     = "data/feedback.txt";
    public static final String COMMENTS_FILE     = "data/comments.txt";
    public static final String PRICES_FILE       = "data/prices.txt";

    public static void writeLine(String filePath, String dataLine, boolean append) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, append))) {
            writer.write(dataLine);
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<String> readAllLines(String filePath) {
        ArrayList<String> lines = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }

    public static void saveUser(User user) {
        writeLine(USERS_FILE, user.toFileString(), true);
    }

    public static void saveAppointment(Appointment appointment) {
        writeLine(APPOINTMENTS_FILE, appointment.toFileString(), true);
    }

    public static void savePayment(Payment payment) {
        writeLine(PAYMENTS_FILE, payment.toFileString(), true);
    }

    public static void saveReceipt(Receipt receipt) {
        writeLine(RECEIPTS_FILE, receipt.toFileString(), true);
    }

    public static void saveFeedback(Feedback feedback) {
        writeLine(FEEDBACK_FILE, feedback.toFileString(), true);
    }

    public static void saveComment(Comment comment) {
        writeLine(COMMENTS_FILE, comment.toFileString(), true);
    }

    public static void saveServicePricing(ServicePricing pricing) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PRICES_FILE, false))) {
            writer.write(pricing.toFileString());
            writer.newLine();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void updateAllUsers(ArrayList<User> users) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(USERS_FILE, false))) {
            for (User u : users) {
                writer.write(u.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void updateAllAppointments(ArrayList<Appointment> appointments) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(APPOINTMENTS_FILE, false))) {
            for (Appointment a : appointments) {
                writer.write(a.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ArrayList<User> loadUsers() {
        ArrayList<User> users = new ArrayList<>();
        ArrayList<String> lines = readAllLines(USERS_FILE);

        for (String line : lines) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split("\\|");

            if (parts.length >= 6) {
                String userID     = parts[0];
                String name       = parts[1];
                String username   = parts[2];
                String password   = parts[3];
                String role       = parts[4];
                String extraField = parts[5];
                boolean mustChange = parts.length >= 7 && Boolean.parseBoolean(parts[6]);

                switch (role) {
                    case "Manager":
                        users.add(new Manager(userID, name, username, password, extraField, mustChange));
                        break;
                    case "Counter Staff":
                        users.add(new CounterStaff(userID, name, username, password, extraField, mustChange));
                        break;
                    case "Technician":
                        users.add(new Technician(userID, name, username, password, extraField, mustChange));
                        break;
                    case "Customer":
                        users.add(new Customer(userID, name, username, password, extraField, mustChange));
                        break;
                }
            }
        }

        return users;
    }

    public static User findUserByUsername(String username) {
        ArrayList<User> users = loadUsers();
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }

    public static ServicePricing loadServicePricing() {
        ArrayList<String> lines = readAllLines(PRICES_FILE);
        if (!lines.isEmpty()) {
            String[] parts = lines.get(0).split("\\|");
            if (parts.length >= 2) {
                try {
                    return new ServicePricing(
                        Double.parseDouble(parts[0]),
                        Double.parseDouble(parts[1])
                    );
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        }
        return new ServicePricing(0.0, 0.0);
    }
}