package org.file.transfer.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;
import org.file.transfer.model.Peer;
import org.file.transfer.network.NetworkManager;

import java.io.File;

public class SendFilesController {

    @FXML
    private void handleSelectFiles() {
        Peer connectedPeer = SessionManager.getInstance().getConnectedPeer();
        if (connectedPeer == null) {
            showAlert("No Connection", "Please connect to a device in Nearby Devices first.");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select File to Send");
        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            sendFileOrFolder(selectedFile, connectedPeer);
        }
    }

    @FXML
    private void handleSelectFolders() {
        Peer connectedPeer = SessionManager.getInstance().getConnectedPeer();
        if (connectedPeer == null) {
            showAlert("No Connection", "Please connect to a device in Nearby Devices first.");
            return;
        }

        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Select Folder to Send");
        File selectedDirectory = directoryChooser.showDialog(null);

        if (selectedDirectory != null) {
            sendFileOrFolder(selectedDirectory, connectedPeer);
        }
    }

    private void sendFileOrFolder(File file, Peer peer) {
        System.out.println("Sending " + file.getName() + " to " + peer.getUsername());
        NetworkManager.getInstance().getClientService().sendFileOrFolder(peer.getIpAddress(), file,
                new org.file.transfer.network.P2PClientService.TransferProgressListener() {
                    @Override
                    public void onProgress(double percentage) {
                        // Could update a progress bar here
                    }

                    @Override
                    public void onComplete(boolean success) {
                        javafx.application.Platform.runLater(() -> {
                            if (success) {
                                showAlert("Transfer Complete", "Successfully sent " + file.getName());
                            } else {
                                showAlert("Transfer Failed", "Failed to send " + file.getName());
                            }
                        });
                    }
                });
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
