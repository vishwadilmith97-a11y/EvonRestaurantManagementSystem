package lk.ijse.evon.evonrestaurentmanagementsystem.controller;

import lk.ijse.evon.evonrestaurentmanagementsystem.dao.UserDAO;
import lk.ijse.evon.evonrestaurentmanagementsystem.model.User;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.PasswordUtil;
import lk.ijse.evon.evonrestaurentmanagementsystem.services.SessionService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.SQLException;

public class LoginController {

    private final UserDAO userDAO = new UserDAO();

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Button btnLogin;

    @FXML
    private Label lblMessage;

    // left half of the window, the food photo goes here
    @FXML
    private StackPane imagePane;

    @FXML
    private ImageView imgBackground;

    // scales the photo so it always fills its half (same idea as css "cover")
    @FXML
    private void initialize() {
        Rectangle clip = new Rectangle();
        clip.widthProperty().bind(imagePane.widthProperty());
        clip.heightProperty().bind(imagePane.heightProperty());
        imagePane.setClip(clip);

        imagePane.widthProperty().addListener((obs, oldValue, newValue) -> fitPhoto());
        imagePane.heightProperty().addListener((obs, oldValue, newValue) -> fitPhoto());
        fitPhoto();
    }

    private void fitPhoto() {
        Image img = imgBackground.getImage();
        double w = imagePane.getWidth();
        double h = imagePane.getHeight();
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        double scale = Math.max(w / img.getWidth(), h / img.getHeight());
        imgBackground.setFitWidth(img.getWidth() * scale);
        imgBackground.setFitHeight(img.getHeight() * scale);
    }

    @FXML
    private void login() {

        String username = txtUsername.getText() == null ? "" : txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password == null || password.isEmpty()) {
            lblMessage.setText("Please enter username and password!");
            return;
        }

        // check the account
        User user;
        try {
            user = userDAO.findByUsername(username);
        } catch (SQLException e) {
            e.printStackTrace();
            lblMessage.setText("Cannot connect to the database!");
            return;
        }

        if (user == null || (user.getPasswordHash() != null && !user.getPasswordHash().startsWith("pbkdf2$")
                && !user.getPasswordHash().startsWith("TEMP_HASH"))) {
            lblMessage.setText("Invalid username or password!");
            return;
        }
        if (user.getPasswordHash() != null && user.getPasswordHash().startsWith("TEMP_HASH")) {
            lblMessage.setText("Password is not set yet. Run update_passwords.sql first.");
            return;
        }
        if (!PasswordUtil.verify(password, user.getPasswordHash())) {
            lblMessage.setText("Invalid username or password!");
            return;
        }
        if (!"Active".equalsIgnoreCase(user.getStatus())) {
            lblMessage.setText("This account is not active!");
            return;
        }

        SessionService.login(user);

        // all good, open the dashboard
        try {

            Parent root = FXMLLoader.load(
                    getClass().getResource("/view/Dashboard.fxml")
            );

            Stage stage = (Stage) btnLogin.getScene().getWindow();

            btnLogin.getScene().setRoot(root);
            stage.setTitle("Evon Restaurant Management System");

        } catch (IOException e) {

            e.printStackTrace();

        }
    }
}
