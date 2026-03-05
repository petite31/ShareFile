package org.file.transfer.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import org.file.transfer.network.NetworkManager;
import java.io.File;

public class SendFilesController {

    @FXML private VBox dropZone;
    @FXML private Label lblSelectedFile;
    @FXML private TextField tfIp;
    @FXML private PasswordField tfPasskey;
    @FXML private Label lblStatus;
    @FXML private ProgressBar progressBar;
    @FXML private Label lblSpeed;
    @FXML private Label lblTime;

    private File selectedFile;

    @FXML
    public void chooseFile() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Chọn file để gửi");
        selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            lblSelectedFile.setText(selectedFile.getName());
            lblStatus.setText("Đã chọn file. Sẵn sàng gửi.");
        }
    }

    @FXML
    public void sendFile() {
        if (selectedFile == null) {
            showAlert("Lỗi", "Vui lòng chọn một file để gửi (Browse Files).");
            return;
        }

        String targetIp = tfIp.getText();
        if (targetIp == null || targetIp.trim().isEmpty()) {
            // Tự động lấy IP của máy đang kết nối ở tab Nearby Devices (nếu có)
            if (SessionManager.getInstance().getConnectedPeer() != null) {
                targetIp = SessionManager.getInstance().getConnectedPeer().getIpAddress();
            } else {
                showAlert("Lỗi", "Vui lòng nhập IP người nhận hoặc kết nối thiết bị trước.");
                return;
            }
        }

        lblStatus.setText("Đang gửi...");
        progressBar.setProgress(0);

        NetworkManager.getInstance().getClientService().sendFileOrFolder(targetIp, selectedFile,
                new org.file.transfer.network.P2PClientService.TransferProgressListener() {
                    @Override
                    public void onProgress(double percentage) {
                        Platform.runLater(() -> {
                            progressBar.setProgress(percentage / 100.0);
                            lblStatus.setText(String.format("Đang gửi... %.1f%%", percentage));
                        });
                    }

                    @Override
                    public void onComplete(boolean success) {
                        Platform.runLater(() -> {
                            if (success) {
                                lblStatus.setText("Hoàn tất!");
                                progressBar.setProgress(1.0);
                                showAlert("Thành công", "Đã gửi file: " + selectedFile.getName());
                            } else {
                                lblStatus.setText("Thất bại");
                                showAlert("Lỗi", "Quá trình gửi file thất bại.");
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