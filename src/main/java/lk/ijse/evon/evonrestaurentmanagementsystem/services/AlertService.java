package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.DialogPane;

import java.util.Optional;

// dialogs for all the screens, so they look the same everywhere
public final class AlertService {

    private AlertService() {
    }

    public static void info(String title, String message) {
        show(Alert.AlertType.INFORMATION, title, message);
    }

    public static void warning(String title, String message) {
        show(Alert.AlertType.WARNING, title, message);
    }

    public static void error(String title, String message) {
        show(Alert.AlertType.ERROR, title, message);
    }

    // true when the user pressed OK
    public static boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alert.setTitle(title);
        alert.setHeaderText(null);
        applyTheme(alert.getDialogPane());
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        applyTheme(alert.getDialogPane());
        alert.showAndWait();
    }

    // dialogs open in their own window, so they need the stylesheet too
    public static void applyTheme(DialogPane pane) {
        java.net.URL css = AlertService.class.getResource("/css/style.css");
        if (css != null) {
            pane.getStylesheets().add(css.toExternalForm());
        }
    }
}
