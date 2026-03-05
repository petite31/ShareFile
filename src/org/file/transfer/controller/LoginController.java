package org.file.transfer.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.file.transfer.db.UserRepository;
import org.file.transfer.model.User;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Button loginButton;

    @FXML
    private Label statusLabel;

    private UserRepository userRepository;

    @FXML
    public void initialize() {
        userRepository = new UserRepository();
    }

    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        User user = userRepository.login(username, password);

        if (user != null) {
            statusLabel.setStyle("-fx-text-fill: green;");
            statusLabel.setText("Login successful!");
            SessionManager.getInstance().setCurrentUser(user);

            // Proceed to Main Layout
            try {
                Parent mainRoot = FXMLLoader.load(getClass().getResource("/view/MainLayout.fxml"));
                Scene mainScene = new Scene(mainRoot);
                Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
                window.setScene(mainScene);
                window.centerOnScreen();
                // We'll initialize Network services from MainLayoutController or here
            } catch (IOException e) {
                e.printStackTrace();
                statusLabel.setText("Error loading main layout.");
            }
        } else {
            statusLabel.setStyle("-fx-text-fill: red;");
            statusLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    public void switchToRegister(ActionEvent event) {
        try {
            Parent registerRoot = FXMLLoader.load(getClass().getResource("/view/Register.fxml"));
            Scene registerScene = new Scene(registerRoot);
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(registerScene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
