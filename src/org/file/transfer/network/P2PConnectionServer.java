package org.file.transfer.network;

import javafx.application.Platform;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class P2PConnectionServer {
    private static final int PORT = 9000;
    private ServerSocket serverSocket;
    private boolean running = false;
    private ConnectionRequestListener connectionListener;
    private FileTransferListener fileTransferListener;
    private ExecutorService executorService = Executors.newCachedThreadPool();

    public interface ConnectionRequestListener {
        boolean onConnectionRequest(String senderIp, String senderUsername);
    }

    public interface FileTransferListener {
        void onFileReceived(String fileName, String senderUsername, boolean success);
    }

    public void setConnectionListener(ConnectionRequestListener listener) {
        this.connectionListener = listener;
    }

    public void setFileTransferListener(FileTransferListener listener) {
        this.fileTransferListener = listener;
    }

    public void startServer() {
        running = true;
        Thread serverThread = new Thread(() -> {
            try {
                serverSocket = new ServerSocket(PORT);
                System.out.println("P2P Connection Server started on port " + PORT);

                while (running) {
                    Socket clientSocket = serverSocket.accept();
                    executorService.submit(() -> handleClientConnection(clientSocket));
                }

            } catch (IOException e) {
                if (running) {
                    System.err.println("P2P Server error: " + e.getMessage());
                }
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
    }

    public void stopServer() {
        running = false;
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
            executorService.shutdownNow();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleClientConnection(Socket socket) {
        try (
                DataInputStream dis = new DataInputStream(socket.getInputStream());
                DataOutputStream dos = new DataOutputStream(socket.getOutputStream())) {
            String requestType = dis.readUTF();

            if (requestType.startsWith("REQUEST:")) {
                String senderUsername = requestType.substring("REQUEST:".length());
                String senderIp = socket.getInetAddress().getHostAddress();

                boolean accepted = false;
                if (connectionListener != null) {
                    accepted = connectionListener.onConnectionRequest(senderIp, senderUsername);
                }

                if (accepted) {
                    dos.writeUTF("REPLY:ACCEPT");
                } else {
                    dos.writeUTF("REPLY:REJECT");
                }
                dos.flush();

            } else if (requestType.startsWith("FILE:")) {
                String[] parts = requestType.split(":", 3);
                String fileName = parts[1]; // Contains relative path
                String senderUsername = parts[2];

                long fileSize = dis.readLong();

                File receiveDir = new File(System.getProperty("user.home"), "Downloads" + File.separator + "ShareFile");
                File receivedFile = new File(receiveDir, fileName);

                // Ensure parent directories exist
                receivedFile.getParentFile().mkdirs();

                try (FileOutputStream fos = new FileOutputStream(receivedFile)) {
                    byte[] buffer = new byte[8192];
                    long totalRead = 0;
                    int read;
                    while (totalRead < fileSize && (read = dis.read(buffer, 0,
                            (int) Math.min(buffer.length, fileSize - totalRead))) != -1) {
                        fos.write(buffer, 0, read);
                        totalRead += read;
                    }
                }

                if (fileTransferListener != null) {
                    Platform.runLater(() -> fileTransferListener.onFileReceived(fileName, senderUsername, true));
                }
            }

        } catch (IOException e) {
            System.err.println("Error handling client connection: " + e.getMessage());
        } finally {
            try {
                if (!socket.isClosed()) {
                    socket.close();
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
