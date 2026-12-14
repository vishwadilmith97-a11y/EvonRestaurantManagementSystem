package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import lk.ijse.evon.evonrestaurentmanagementsystem.model.User;

// keeps the logged in user while the app is running
public final class SessionService {

    private static User currentUser;

    private SessionService() {
    }

    public static void login(User user) {
        currentUser = user;
    }

    public static void clear() {
        currentUser = null;
    }

    public static User getUser() {
        return currentUser;
    }

    // employee_id of the logged in user, null if the account has no employee
    public static Integer getEmployeeId() {
        return currentUser == null ? null : currentUser.getEmployeeId();
    }
}
