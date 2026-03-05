package org.file.transfer.network;

import org.file.transfer.controller.SessionManager;

import java.io.*;
import java.net.Socket;
import java.nio.file.Files;

public class P2PClientService {
    private static final int PORT = 9000;

    public interface TransferProgressListener {
        void onProgress(double percentage);

        void onComplete(boolean success);
    }

    public boolean requestConnection(String targetIp) {
        try (Socket socket = new Socket(targetIp, PORT);
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream());
                DataInputStream dis = new DataInputStream(socket.getInputStream())) {

            String username = SessionManager.getInstance().getCurrentUser().getUsername();
            dos.writeUTF("REQUEST:" + username);
            dos.flush();

            String response = dis.readUTF();
            return "REPLY:ACCEPT".equals(response);

        } catch (IOException e) {
            System.err.println("Connection request failed: " + e.getMessage());
            return false;
        }
    }

    public void sendFileOrFolder(String targetIp, File fileOrDir, TransferProgressListener listener) {
        new Thread(() -> {
            boolean success = sendRecursive(targetIp, fileOrDir, fileOrDir.getParentFile(), listener);
            if (listener != null) {
                listener.onComplete(success);
            }
        }).start();
    }

    private boolean sendRecursive(String targetIp, File currentFile, File baseDir, TransferProgressListener listener) {
        if (currentFile.isDirectory()) {
            File[] children = currentFile.listFiles();
            if (children != null) {
                for (File child : children) {
                    if (!sendRecursive(targetIp, child, baseDir, listener)) {
                        return false;
                    }
                }
            }
            return true;
        } else {
            return sendSingleFile(targetIp, currentFile, baseDir, listener);
        }
    }

    private boolean sendSingleFile(String targetIp, File file, File baseDir, TransferProgressListener listener) {
        try (Socket socket = new Socket(targetIp, PORT);
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {

            // Get relative path from baseDir to preserve folder structure
            String relativePath = baseDir.toURI().relativize(file.toURI()).getPath();
            String username = SessionManager.getInstance().getCurrentUser().getUsername();

            dos.writeUTF("FILE:" + relativePath + ":" + username);
            dos.writeLong(file.length());
            dos.flush();

            long fileSize = file.length();
            long totalSent = 0;
            try (FileInputStream fis = new FileInputStream(file)) {
                byte[] buffer = new byte[8192];
                int read;
                while ((read = fis.read(buffer)) != -1) {
                    dos.write(buffer, 0, read);
                    totalSent += read;
                    if (listener != null) {
                        double progress = (double) totalSent / fileSize;
                        listener.onProgress(progress * 100);
                    }
                }
                dos.flush();
            }
            return true;
        } catch (IOException e) {
            System.err.println("File transfer failed for " + file.getName() + ": " + e.getMessage());
            return false;
        }
    }
}
