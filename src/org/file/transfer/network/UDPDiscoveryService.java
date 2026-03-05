package org.file.transfer.network;

import javafx.application.Platform;
import org.file.transfer.controller.SessionManager;
import org.file.transfer.model.Peer;

import java.io.IOException;
import java.net.*;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;

public class UDPDiscoveryService {

    private static final int DISCOVERY_PORT = 8888;
    private static final String BROADCAST_ADDRESS = "255.255.255.255";
    private DatagramSocket socket;
    private boolean running = false;
    private Set<Peer> discoveredPeers = new HashSet<>();
    private PeerDiscoveryListener listener;

    public interface PeerDiscoveryListener {
        void onPeerDiscovered(Set<Peer> peers);
    }

    public void setListener(PeerDiscoveryListener listener) {
        this.listener = listener;
    }

    public void startDiscovery() {
        try {
            socket = new DatagramSocket(DISCOVERY_PORT);
            socket.setBroadcast(true);
            running = true;

            // Start listening thread
            Thread listenThread = new Thread(this::listenForBroadcasts);
            listenThread.setDaemon(true);
            listenThread.start();

            // Broadcast presence initially and periodically
            Thread broadcastThread = new Thread(this::broadcastPresenceLoop);
            broadcastThread.setDaemon(true);
            broadcastThread.start();

            System.out.println("UDP Discovery Service started on port " + DISCOVERY_PORT);

        } catch (SocketException e) {
            System.err.println("Could not start UDP discovery: " + e.getMessage());
        }
    }

    public void stopDiscovery() {
        running = false;
        if (socket != null && !socket.isClosed()) {
            socket.close();
        }
    }

    private void listenForBroadcasts() {
        byte[] buffer = new byte[1024];
        while (running) {
            try {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                socket.receive(packet);

                String message = new String(packet.getData(), 0, packet.getLength());
                String senderAddress = packet.getAddress().getHostAddress();

                // Ignore our own broadcasts
                if (isLocalAddress(packet.getAddress())) {
                    continue;
                }

                if (message.startsWith("DISCOVER:")) {
                    String username = message.substring("DISCOVER:".length());
                    Peer newPeer = new Peer(senderAddress, username);
                    boolean added = discoveredPeers.add(newPeer);

                    if (added && listener != null) {
                        Platform.runLater(() -> listener.onPeerDiscovered(new HashSet<>(discoveredPeers)));
                    }

                    // Reply back to the sender
                    sendReply(packet.getAddress());

                } else if (message.startsWith("DISCOVER_REPLY:")) {
                    String username = message.substring("DISCOVER_REPLY:".length());
                    Peer newPeer = new Peer(senderAddress, username);
                    boolean added = discoveredPeers.add(newPeer);

                    if (added && listener != null) {
                        Platform.runLater(() -> listener.onPeerDiscovered(new HashSet<>(discoveredPeers)));
                    }
                }

            } catch (IOException e) {
                if (running) {
                    System.err.println("Error receiving UDP packet: " + e.getMessage());
                }
            }
        }
    }

    private void broadcastPresenceLoop() {
        while (running) {
            try {
                if (SessionManager.getInstance().isLoggedIn()) {
                    String username = SessionManager.getInstance().getCurrentUser().getUsername();
                    String message = "DISCOVER:" + username;
                    byte[] sendData = message.getBytes();

                    // Optional: Broadcast to all network interfaces
                    DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length,
                            InetAddress.getByName(BROADCAST_ADDRESS), DISCOVERY_PORT);
                    try {
                        socket.send(sendPacket);
                    } catch (IOException e) {
                        // ignore if some interfaces can't broadcast
                    }
                }

                // Broadcast every 5 seconds
                Thread.sleep(5000);

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } catch (Exception e) {
                if (running) {
                    System.err.println("Error broadcasting presence: " + e.getMessage());
                }
            }
        }
    }

    private void sendReply(InetAddress targetAddress) {
        if (!SessionManager.getInstance().isLoggedIn())
            return;

        try {
            String username = SessionManager.getInstance().getCurrentUser().getUsername();
            String replyMessage = "DISCOVER_REPLY:" + username;
            byte[] sendData = replyMessage.getBytes();
            DatagramPacket sendPacket = new DatagramPacket(sendData, sendData.length, targetAddress, DISCOVERY_PORT);
            socket.send(sendPacket);
        } catch (IOException e) {
            System.err.println("Error sending discovery reply: " + e.getMessage());
        }
    }

    private boolean isLocalAddress(InetAddress address) {
        try {
            // Check if it's a loopback
            if (address.isAnyLocalAddress() || address.isLoopbackAddress()) {
                return true;
            }
            // Check against local network interfaces
            return NetworkInterface.getByInetAddress(address) != null;
        } catch (SocketException e) {
            return false;
        }
    }
}
