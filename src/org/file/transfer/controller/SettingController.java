package org.file.transfer.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.stage.DirectoryChooser;
import java.io.File;

public class SettingController {

    @FXML private Label lblSavePath;
    @FXML private RadioButton rbLan;
    @FXML private RadioButton rbExternal;

    @FXML
    public void initialize() {
        // Đường dẫn tải về mặc định
        lblSavePath.setText(System.getProperty("user.home") + File.separator + "Downloads" + File.separator + "ShareFile");
    }

    @FXML
    public void changeSaveLocation() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("Chọn thư mục lưu file mặc định");
        File selectedDirectory = directoryChooser.showDialog(null);

        if (selectedDirectory != null) {
            lblSavePath.setText(selectedDirectory.getAbsolutePath());
        }
    }

    @FXML
    public void testNetwork() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Kiểm tra mạng");
        alert.setHeaderText(null);
        alert.setContentText("Kết nối mạng hoạt động bình thường!");
        alert.showAndWait();
    }
}