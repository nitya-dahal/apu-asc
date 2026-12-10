package logic;

import model.*;
import util.FileManager;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class CounterStaffContoller {
	// ==========================================
    // 1. EDITT PROFILE 
    // ==========================================
	
	public static boolean updateProfile(String userID, String newName, String newUsername, String newPassword, String phoneNumber) {
        if (userID == null || newName == null || newUsername == null || newPassword == null) {
            return false;
        }
        
        //Validations
        if (userID == null || userID.trim().isEmpty() || 
                newName == null || newName.trim().isEmpty() || 
                newUsername == null || newUsername.trim().isEmpty() || 
                newPassword == null || newPassword.trim().isEmpty()) {
                System.err.println("Error: Required fields cannot be empty.");
                return false;
            }
        
        //Password Validation.
        if (newPassword.length() < 8) {
            System.err.println("Error: Password must be at least 8 characters.");
            return false;
        }
        
        //PhonenNumber format validations
        String cleanPhone = (phoneNumber != null) ? phoneNumber.replaceAll("\\D", "") : "";
        if (cleanPhone.length() != 10) {
            System.err.println("Validation Fault: Phone number must be exactly 10 digits.");
            return false;
        }
        
        try {
            ArrayList<User> allUsers = FileManager.loadUsers();
            boolean found = false;

            for (User u : allUsers) {
                if (u.getUserID().equals(userID) && u instanceof model.CounterStaff) {
                	//Logical validation
                	if(!u.getUsername().equalsIgnoreCase(newUsername)) {
                		if (FileManager.findUserByUsername(newUsername) != null) {
                            System.err.println("Username is already taken.");
                            return false;
                        }
                	}
                    u.setName(capitalise(newName));
                    u.setUsername(newUsername);
                    u.setPassword(newPassword);
                    
                    // Flip the flag to false now that they have set their own password
                    u.setMustChangePassword(false);
                    
                    // If they are Counter Staff, handle the extra field (phone number)
                    if (u instanceof CounterStaff) {
                        ((CounterStaff) u).setPhoneNumber(cleanPhone);
                    }
                    
                    found = true;
                    break;
                }
            }

            if (found) {
                FileManager.updateAllUsers(allUsers);
                return true;
            }
        } catch (Exception e) {
            System.err.println("Error updating profile: " + e.getMessage());
        }
        return false;
    }
    

	
	// ==========================================
    // 2. CUSTOMER MANAGEMENT SUB-SYSTEM (CRUD)
    // ==========================================
	
	//Extract Customer's entities from the main users database text file.
	public ArrayList<Customer> getAllCustomers() {
        ArrayList<Customer> customerList = new ArrayList<>();
        try {
            ArrayList<User> globalUsers = FileManager.loadUsers();
            for (User user : globalUsers) {
                if (user instanceof Customer) {
                    customerList.add((Customer) user);
                }
            }
        }catch (NullPointerException npe) {
        	System.err.println("NullPointer Error: User collections map initialized improperly -> " + npe.getMessage());
        }catch (Exception e) {
            System.err.println("Execution Error: Failed to extract customer database lines -> " + e.getMessage());
        }
        return customerList;
	}
	
	//Registering new customers into users.txt with auto-incremention
	
	public boolean registerNewCustomer(String name, String username, String password, String carPlateNumber) {
        // Robust Validation Handling
        if (name == null || username == null || password == null || carPlateNumber == null ||
            name.trim().isEmpty() || username.trim().isEmpty() || carPlateNumber.trim().isEmpty()) {
            System.err.println("Validation Fault: Registration fields cannot be left empty.");
            return false;
        }

        try {
            // Check if a user name is already taken to prevent database corruption
            if (FileManager.findUserByUsername(username.trim()) != null) {
                System.err.println("Validation Fault: Username '" + username + "' is already taken.");
                return false;
            }
            
            //password validation
            if (password.length() < 8) {
                System.err.println("Validation Fault: Password must be at least 8 characters.");
                return false;
            }
       
            //Generate next available numerical ID string
            int uniqueIDNumber = getAllCustomers().size() + 1;
            String derivedID = "C" + String.format("%03d", uniqueIDNumber);
            
            Customer customerObj = new Customer(derivedID, name.trim(), username.trim(), password, carPlateNumber.trim(), false);
            
         // Append data row safely to users data file using your utility
            FileManager.writeLine(FileManager.USERS_FILE, customerObj.toFileString(), true);
            return true;
        } catch (Exception e) {
            System.err.println("Execution Failure: Couldn't write new user account to file -> " + e.getMessage());
            return false;
        }
	}
	
	//Updates existing customer;s profile details.
	public boolean updateCustomerProfile(String customerID, String newName, String newUsername, String newPassword, String newCarPlate) {
	    if (customerID == null || newName.isEmpty() || newUsername.isEmpty() || newCarPlate.isEmpty()) {
	        return false;
	    }
	    
	    try {
	        ArrayList<User> globalUsers = util.FileManager.loadUsers();
	        boolean found = false;
	        
	        for (User u : globalUsers) {
	            // Find the targeted user and strictly verify they are a Customer
	            if (u.getUserID().equals(customerID) && u instanceof model.Customer) {
	                model.Customer c = (model.Customer) u;
	                c.setName(newName);
	                c.setUsername(newUsername);
	                // Only update password if a new one was provided
	                if (newPassword != null && !newPassword.trim().isEmpty()) {
	                    c.setPassword(newPassword.trim());
	                }
	                c.setCarPlateNumber(newCarPlate);
	                found = true;
	                break;
	            }
	        }
	        
	        if (found) {
	            // Save the updated list back to users.txt using your existing file utility
	            FileManager.updateAllUsers(globalUsers);
	            return true;
	            
	        }
	    } catch (Exception e) {
	        System.err.println("Error updating customer profile: " + e.getMessage());
	    }
	    return false;
	}
	
	//Deletes a customer account from users.txt by their ID.
	public boolean deleteCustomerAccount(String customerID) {
	    if (customerID == null || customerID.isEmpty()) {
	        return false;
	    }
	    
	    try {
	        ArrayList<User> globalUsers = util.FileManager.loadUsers();
	        model.User target = null;
	        
	        for (model.User u : globalUsers) {
	            if (u.getUserID().equals(customerID) && u instanceof model.Customer) {
	                target = u;
	                break;
	            }
	        }
	        
	        if (target != null) {
	            globalUsers.remove(target);
	            FileManager.updateAllUsers(globalUsers);
	            return true;
	 
	        }
	    } catch (Exception e) {
	        System.err.println("Error deleting customer account: " + e.getMessage());
	    }
	    return false;
	}
	
	// ==========================================
    // 3. APPOINTMENT MANAGEMENT SUB-SYSTEM
    // ==========================================

    
    // Parses and converts data/appointments.txt lines directly into operational model objects.
	
    public ArrayList<Appointment> getAllAppointments() {
        ArrayList<Appointment> appointments = new ArrayList<>();
        try {
            ArrayList<String> fileLines = FileManager.readAllLines(FileManager.APPOINTMENTS_FILE);
            for (String row : fileLines) {
                if (row.trim().isEmpty()) continue;
                String[] segments = row.split("\\|");
                if (segments.length >= 8) {
                    appointments.add(new Appointment(
                        segments[0], segments[1], segments[2], segments[3],
                        segments[4], segments[5], segments[6], segments[7]
                    ));
                }
            }
        } catch (Exception e) {
            System.err.println("Execution Error: Could not read appointments archive -> " + e.getMessage());
        }
        return appointments;
    }

    
     //Books a vehicle service appointment and verifies scheduled resource availability.
     
    public boolean bookServiceAppointment(String customerID, String staffID, String technicianID, 
                                          String serviceType, String dateStr, String timeStr) {
        // Essential Validation Guards
        if (customerID == null || technicianID == null || serviceType == null || dateStr == null || timeStr == null ||
            customerID.isEmpty() || technicianID.isEmpty() || dateStr.isEmpty() || timeStr.isEmpty()) {
            System.err.println("Validation Fault: Missing critical booking assignment metrics.");
            return false;
        }

        try {
        	//Validate Date text string formatting
        	LocalDate.parse(dateStr);
        	
            ArrayList<Appointment> existingBookings = getAllAppointments();
            
            //Extra: Scan for outstanding financial balances.
            for (Appointment appt : existingBookings) {
                if (appt.getCustomerID().equalsIgnoreCase(customerID) && appt.getStatus().equalsIgnoreCase("Unpaid")) {
                    System.err.println("Financial Hold: Customer " + customerID + " has outstanding unpaid service accounts.");
                    return false;
                }
            }

            // Resource Conflict Prevention: Check if the technician is already busy at that exact date and time
            for (Appointment appt : existingBookings) {
                if (appt.getTechnicianID().equalsIgnoreCase(technicianID) &&
                    appt.getAppointmentDate().equals(dateStr) &&
                    appt.getAppointmentTime().equals(timeStr) &&
                    !appt.getStatus().equalsIgnoreCase("Completed")) {
                    System.err.println("Scheduling Conflict: Selected Technician is occupied at this specific time frame.");
                    return false;
                }
            }

            // Generate secure sequential appointment index code
            int nextIndex = existingBookings.size() + 1001;
            String generatedApptID = "A" + String.format("%03d", nextIndex);

            Appointment freshAppointment = new Appointment(
                generatedApptID, customerID, staffID, technicianID, 
                serviceType, dateStr, timeStr, "Assigned"
            );

            FileManager.writeLine(FileManager.APPOINTMENTS_FILE, freshAppointment.toFileString(), true);
            return true;
        } catch (DateTimeParseException dtpe) {
            System.err.println("Date Parsing Exception: Date field string format must match YYYY-MM-DD standard -> " + dtpe.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Execution Failure: Cannot save scheduled appointment details -> " + e.getMessage());
            return false;
        }
    }
    
    // ==========================================
    // 4. PAYMENT & INVOICE RECEIPT SUB-SYSTEM
    // ==========================================

    
     // Registers transactions by pulling global pricing structures from file storage and printing matching invoice headers.
     
    public boolean collectPaymentAndGenerateReceipt(String appointmentID, String serviceType) {
        try {
            // 1. Fetch live pricing model records directly using your FileManager utility hook
            ServicePricing dynamicPricing = FileManager.loadServicePricing();
            double calculatedPrice = dynamicPricing.getPriceByServiceType(serviceType);
            
            
            if (calculatedPrice <= 0.0) {
                // Fallback logical guard in case data/prices.txt is missing or un-configured
                calculatedPrice = serviceType.equalsIgnoreCase("Major Service") ? 350.00 : 120.00;
            }

            String currentSystemDate = java.time.LocalDate.now().toString();

            // 2. Read existing payments to accurately compute auto-increment ID
            ArrayList<String> existingPayLines = FileManager.readAllLines(FileManager.PAYMENTS_FILE);
            String newPaymentID = "PAY" + (existingPayLines.size() + 5001);
            Payment paymentObj = new Payment(newPaymentID, appointmentID, calculatedPrice, currentSystemDate);

            // Log down payment transaction trace
            FileManager.writeLine(FileManager.PAYMENTS_FILE, paymentObj.toFileString(), true);

            // 3. Automatically link and write out matching official Invoice Receipt
            ArrayList<String> existingReceiptLines = FileManager.readAllLines(FileManager.RECEIPTS_FILE);
            String newReceiptID = "REC" + (existingReceiptLines.size() + 7001);
            Receipt receiptObj = new Receipt(newReceiptID, newPaymentID, currentSystemDate, appointmentID, serviceType, calculatedPrice);
            
            FileManager.writeLine(FileManager.RECEIPTS_FILE, receiptObj.toFileString(), true);
            
            return true;
        }catch (NumberFormatException nfe) {
        	System.err.println("Data Type Parsing Error: Invalid pricing values encountered inside text repository file ->" + nfe.getMessage());
        	return false;
        } catch (Exception e) {
            System.err.println("Execution Failure: Process payment pipeline broken -> " + e.getMessage());
            return false;
        }
    }

                    
    //Helper: Capitalizes first letter of each word.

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