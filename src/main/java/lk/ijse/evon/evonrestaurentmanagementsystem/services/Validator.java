package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import java.math.BigDecimal;

// simple input checks used by the forms
public final class Validator {

    private Validator() {
    }

    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    // phone is optional, but if it is typed it must be 9-15 digits (a leading + is ok)
    public static boolean isValidPhone(String s) {
        return isBlank(s) || s.trim().matches("^\\+?[0-9]{9,15}$");
    }

    // returns null when the text is not a valid number
    public static BigDecimal parseDecimal(String s) {
        if (isBlank(s)) {
            return null;
        }
        try {
            return new BigDecimal(s.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
