package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import org.file.transfer.db.HistoryRepository;
import org.file.transfer.model.TransferHistory;
import org.file.transfer.network.NetworkManager;
import org.file.transfer.network.P2PConnectionServer;

import java.util.List;

public class ReceiverFilesController implements P2PConnectionServer.FileTransferListener {

    @FXML
    private ListView<String> historyListView;

    private HistoryRepository historyRepository = new HistoryRepository();
    private ObservableList<String> displayList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        historyListView.setItems(displayList);
        loadHistory();

        // Listen for new incoming files to update the list in real-time
        NetworkManager.getInstance().getConnectionServer().setFileTransferListener(this);
    }

    private void loadHistory() {
        if (!SessionManager.getInstance().isLoggedIn())
            return;

        String username = SessionManager.getInstance().getCurrentUser().getUsername();
        List<TransferHistory> historyList = historyRepository.getTransferHistoryForUser(username);

        displayList.clear();
        for (TransferHistory history : historyList) {
            String displayStr = String.format("[%s] %s -> %s : %s (%s)",
                    history.getTransferTime().toString(),
                    history.getSenderUsername(),
                    history.getReceiverUsername(),
                    history.getFileName(),
                    history.getStatus());
            displayList.add(displayStr);
        }
    }

    @Override
    public void onFileReceived(String fileName, String senderUsername, boolean success) {
        String receiverUsername = SessionManager.getInstance().getCurrentUser().getUsername();
        String status = success ? "COMPLETED" : "FAILED";

        TransferHistory history = new TransferHistory(fileName, senderUsername, receiverUsername, status,
                java.time.LocalDateTime.now());
        historyRepository.saveTransferHistory(history);

        Platform.runLater(this::loadHistory);
    }
}
