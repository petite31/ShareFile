package org.file.transfer.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import org.file.transfer.model.User;

public class HomeController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label statsLabel; // Could add simple stats if added to FXML

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLoggedIn()) {
            User user = SessionManager.getInstance().getCurrentUser();
            if (welcomeLabel != null) {
                welcomeLabel.setText("Welcome back, " + user.getUsername() + "!");
            }
        }
    }
}
