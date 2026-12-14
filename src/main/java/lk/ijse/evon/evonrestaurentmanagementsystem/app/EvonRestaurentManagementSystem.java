
package lk.ijse.evon.evonrestaurentmanagementsystem.app;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class EvonRestaurentManagementSystem extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Parent root = FXMLLoader.load(
                getClass().getResource("/view/Login.fxml")
        );

        Scene scene = new Scene(root);
        stage.setTitle("Evon Restaurant Management System");
        stage.setScene(scene);
        stage.setMinWidth(1000);
        stage.setMinHeight(740);
        stage.setResizable(true);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
