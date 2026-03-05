package org.file.transfer.model;

import java.time.LocalDateTime;

public class TransferHistory {
    private int id;
    private String fileName;
    private String senderUsername;
    private String receiverUsername;
    private String status; // e.g., "COMPLETED", "FAILED"
    private LocalDateTime transferTime;

    public TransferHistory(int id, String fileName, String senderUsername, String receiverUsername, String status, LocalDateTime transferTime) {
        this.id = id;
        this.fileName = fileName;
        this.senderUsername = senderUsername;
        this.receiverUsername = receiverUsername;
        this.status = status;
        this.transferTime = transferTime;
    }

    public TransferHistory(String fileName, String senderUsername, String receiverUsername, String status, LocalDateTime transferTime) {
        this.fileName = fileName;
        this.senderUsername = senderUsername;
        this.receiverUsername = receiverUsername;
        this.status = status;
        this.transferTime = transferTime;
    }

    public int getId() {
        return id;
    }

    public String getFileName() {
        return fileName;
    }

    public String getSenderUsername() {
        return senderUsername;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getTransferTime() {
        return transferTime;
    }
}
