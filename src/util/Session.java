package util;

import model.User;

public class Session {

    private static User loggedInUser = null;

    public static void login(User user) {
        loggedInUser = user;
    }

    public static void logout() {
        loggedInUser = null;
    }

    public static User getLoggedInUser() {
        return loggedInUser;
    }

    public static boolean isLoggedIn() {
        return loggedInUser != null;
    }

    public static String getRole() {
        if (loggedInUser != null) {
            return loggedInUser.getRole();
        }
        return null;
    }

    public static boolean requiresPasswordChange() {
        return loggedInUser != null && loggedInUser.isMustChangePassword();
    }
}