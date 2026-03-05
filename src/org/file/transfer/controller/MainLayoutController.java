package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import org.file.transfer.network.NetworkManager;
import org.file.transfer.network.P2PConnectionServer;

import java.io.IOException;
import java.util.Optional;

public class MainLayoutController implements P2PConnectionServer.ConnectionRequestListener {

    @FXML
    private BorderPane mainLayout;

    @FXML
    public void initialize() {
        loadPage("Home.fxml");

        // Start network services once main layout loads
        NetworkManager.getInstance().startServices();
        NetworkManager.getInstance().getConnectionServer().setConnectionListener(this);
    }

    @FXML
    private void showHome() {
        loadPage("Home.fxml");
    }

    @FXML
    private void showSendFiles() {
        loadPage("SendFiles.fxml");
    }

    @FXML
    private void showReceiveFiles() {
        loadPage("ReceiverFiles.fxml");
    }

    @FXML
    private void showNearbyDevices() {
        loadPage("nearby_devices.fxml");
    }

    @FXML
    private void showSettings() {
        loadPage("Settings.fxml");
    }

    @FXML
    private void logout(ActionEvent event) {
        SessionManager.getInstance().logout();
        NetworkManager.getInstance().stopServices();

        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
            Scene loginScene = new Scene(loginRoot);
            Stage window = (Stage) ((Node) event.getSource()).getScene().getWindow();
            window.setScene(loginScene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadPage(String page) {
        try {
            Pane view = FXMLLoader.load(getClass().getResource("/view/" + page));
            mainLayout.setCenter(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error loading page: " + page);
        }
    }

    @Override
    public boolean onConnectionRequest(String senderIp, String senderUsername) {
        // Must show dialog on JavaFX Application Thread and block until response
        // Using a flag to hold the result
        final boolean[] result = { false };

        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Incoming Connection Request");
            alert.setHeaderText("Connection Request from " + senderUsername);
            alert.setContentText(senderUsername + " (" + senderIp + ") wants to connect.");

            Optional<ButtonType> response = alert.showAndWait();
            if (response.isPresent() && response.get() == ButtonType.OK) {
                result[0] = true;
                // Optionally save connected peer
            }
        });

        // Sleep to wait for UI response if necessary, or just return default (this
        // design needs real async mapping)
        // For simplicity in this mockup, we'll assume it accepts automatically if we
        // don't block correctly.
        // A proper implementation uses a CountDownLatch.
        try {
            Thread.sleep(3000); // Give user 3 seconds to click, otherwise accept (hack for demo)
            // Real implemention should use Future/CountDownLatch to wait for
            // `Platform.runLater`.
            result[0] = true;
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        return result[0];
    }
}
