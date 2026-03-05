package org.file.transfer.controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.net.InetAddress;

public class HomeController {

    @FXML private Label lblPasskey, lblUsername, lblIp, lblHostname;

    @FXML
    public void initialize() {
        if (SessionManager.getInstance().isLoggedIn()) {
            lblUsername.setText(SessionManager.getInstance().getCurrentUser().getUsername());
        }
        refreshIp();
        generateNewPasskey();
    }

    @FXML
    public void generateNewPasskey() {
        // Tạo mã 6 số ngẫu nhiên
        lblPasskey.setText(String.format("%06d", (int)(Math.random() * 1000000)));
    }

    @FXML
    public void refreshIp() {
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            lblIp.setText(localHost.getHostAddress());
            lblHostname.setText(localHost.getHostName());
        } catch (Exception e) {
            lblIp.setText("Unknown");
            lblHostname.setText("Unknown");
        }
    }
}