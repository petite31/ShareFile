package org.file.transfer.network;

public class NetworkManager {
    private static NetworkManager instance;
    private UDPDiscoveryService discoveryService;
    private P2PConnectionServer connectionServer;
    private P2PClientService clientService;

    private NetworkManager() {
        discoveryService = new UDPDiscoveryService();
        connectionServer = new P2PConnectionServer();
        clientService = new P2PClientService();
    }

    public static NetworkManager getInstance() {
        if (instance == null) {
            instance = new NetworkManager();
        }
        return instance;
    }

    public UDPDiscoveryService getDiscoveryService() {
        return discoveryService;
    }

    public P2PConnectionServer getConnectionServer() {
        return connectionServer;
    }

    public P2PClientService getClientService() {
        return clientService;
    }

    public void startServices() {
        discoveryService.startDiscovery();
        connectionServer.startServer();
    }

    public void stopServices() {
        discoveryService.stopDiscovery();
        connectionServer.stopServer();
    }
}
