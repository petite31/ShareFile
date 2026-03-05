package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.file.transfer.model.Peer;
import org.file.transfer.network.NetworkManager;
import org.file.transfer.network.UDPDiscoveryService;
import java.util.Set;

public class NearbyDevicesController implements UDPDiscoveryService.PeerDiscoveryListener {

    @FXML private TableView<Peer> tablePeers;
    @FXML private TableColumn<Peer, String> colName;
    @FXML private TableColumn<Peer, String> colIp;

    @FXML
    public void initialize() {
        // Map thuộc tính từ class Peer vào cột
        colName.setCellValueFactory(new PropertyValueFactory<>("username"));
        colIp.setCellValueFactory(new PropertyValueFactory<>("ipAddress"));

        NetworkManager.getInstance().getDiscoveryService().setListener(this);
    }

    @Override
    public void onPeerDiscovered(Set<Peer> peers) {
        Platform.runLater(() -> {
            tablePeers.getItems().clear();
            tablePeers.getItems().addAll(peers);
        });
    }

    @FXML
    private void connectToPeer() {
        Peer selected = tablePeers.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Lỗi", "Vui lòng chọn một thiết bị để kết nối.");
            return;
        }

        new Thread(() -> {
            boolean accepted = NetworkManager.getInstance().getClientService().requestConnection(selected.getIpAddress());
            Platform.runLater(() -> {
                if (accepted) {
                    SessionManager.getInstance().setConnectedPeer(selected);
                    showAlert("Thành công", "Đã kết nối với " + selected.getUsername());
                } else {
                    showAlert("Từ chối", "Người dùng đã từ chối hoặc không phản hồi.");
                }
            });
        }).start();
    }

    @FXML
    private void refreshPeers() {
        tablePeers.getItems().clear();
        // Có thể gọi lại hàm startDiscovery() nếu cần thiết
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}