package lk.ijse.evon.evonrestaurentmanagementsystem.services;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;

// opens another screen (/view/<name>.fxml) in the current window
public final class NavigationService {

    private NavigationService() {
    }

    public static void navigate(Node source, String fxmlName) {
        try {
            Parent root = FXMLLoader.load(NavigationService.class.getResource("/view/" + fxmlName + ".fxml"));
            Scene scene = source.getScene();
            scene.setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
            AlertService.error("Navigation error", "Could not open " + fxmlName + " screen:\n" + e.getMessage());
        }
    }
}
