package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import org.file.transfer.db.HistoryRepository;
import org.file.transfer.model.Peer;
import org.file.transfer.model.TransferHistory;
import org.file.transfer.network.NetworkManager;
import org.file.transfer.network.UDPDiscoveryService;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;

public class NearbyDevicesController implements UDPDiscoveryService.PeerDiscoveryListener {

    @FXML
    private ListView<Peer> devicesListView;

    private HistoryRepository historyRepository = new HistoryRepository();

    @FXML
    public void initialize() {
        // Setup listener for incoming connection requests defined in
        // MainLayoutController usually,
        // but let's handle discovery here.
        NetworkManager.getInstance().getDiscoveryService().setListener(this);
    }

    @Override
    public void onPeerDiscovered(Set<Peer> peers) {
        devicesListView.getItems().clear();
        devicesListView.getItems().addAll(peers);
    }

    @FXML
    private void connectToSelected() {
        Peer selected = devicesListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Selection Error", "Please select a device to connect to.");
            return;
        }

        // Run UI task to show connecting
        new Thread(() -> {
            boolean accepted = NetworkManager.getInstance().getClientService()
                    .requestConnection(selected.getIpAddress());
            Platform.runLater(() -> {
                if (accepted) {
                    SessionManager.getInstance().setConnectedPeer(selected);
                    showAlert("Connection Successful", "You are now connected to " + selected.getUsername());
                } else {
                    showAlert("Connection Rejected", "The user rejected your connection request or is unavailable.");
                }
            });
        }).start();
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
