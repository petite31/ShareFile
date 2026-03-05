package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import org.file.transfer.db.HistoryRepository;
import org.file.transfer.model.TransferHistory;
import org.file.transfer.network.NetworkManager;
import org.file.transfer.network.P2PConnectionServer;

public class ReceiverFilesController implements P2PConnectionServer.FileTransferListener {

    @FXML private TableView<TransferHistory> allTable;
    @FXML private TableColumn<TransferHistory, String> colType;
    @FXML private TableColumn<TransferHistory, String> colPeer;
    @FXML private TableColumn<TransferHistory, String> colFile;
    @FXML private TableColumn<TransferHistory, String> colTime;
    @FXML private TableColumn<TransferHistory, String> colStatus;

    // Khai báo thêm để FXML không báo lỗi Null
    @FXML private TableView<TransferHistory> sentTable;
    @FXML private TableView<TransferHistory> receivedTable;

    private HistoryRepository historyRepository = new HistoryRepository();

    @FXML
    public void initialize() {
        // Ánh xạ dữ liệu vào các cột của bảng All
        if (colFile != null) colFile.setCellValueFactory(new PropertyValueFactory<>("fileName"));
        if (colStatus != null) colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        if (colTime != null) colTime.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTransferTime().toString()));

        if (colPeer != null) colPeer.setCellValueFactory(cellData -> {
            String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
            String peer = cellData.getValue().getSenderUsername().equals(currentUser)
                    ? cellData.getValue().getReceiverUsername()
                    : cellData.getValue().getSenderUsername();
            return new SimpleStringProperty(peer);
        });

        if (colType != null) colType.setCellValueFactory(cellData -> {
            String currentUser = SessionManager.getInstance().getCurrentUser().getUsername();
            return new SimpleStringProperty(cellData.getValue().getSenderUsername().equals(currentUser) ? "Sent" : "Received");
        });

        NetworkManager.getInstance().getConnectionServer().setFileTransferListener(this);
        loadHistory();
    }

    @FXML
    public void refresh() {
        loadHistory();
    }

    @FXML
    public void handleDeleteAll() {
        if (allTable != null) {
            allTable.getItems().clear();
            // TODO: Bổ sung logic xoá Database ở đây nếu cần
        }
    }

    private void loadHistory() {
        if (!SessionManager.getInstance().isLoggedIn()) return;
        String username = SessionManager.getInstance().getCurrentUser().getUsername();
        if (allTable != null) {
            allTable.getItems().setAll(historyRepository.getTransferHistoryForUser(username));
        }
    }

    @Override
    public void onFileReceived(String fileName, String senderUsername, boolean success) {
        String receiverUsername = SessionManager.getInstance().getCurrentUser().getUsername();
        TransferHistory history = new TransferHistory(fileName, senderUsername, receiverUsername, success ? "COMPLETED" : "FAILED", java.time.LocalDateTime.now());
        historyRepository.saveTransferHistory(history);

        Platform.runLater(this::loadHistory);
    }
}