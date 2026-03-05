package org.file.transfer.model;

public class Peer {
    private String ipAddress;
    private String username;

    public Peer(String ipAddress, String username) {
        this.ipAddress = ipAddress;
        this.username = username;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public String getUsername() {
        return username;
    }

    @Override
    public String toString() {
        return username + " (" + ipAddress + ")";
    }

    // hashCode and equals for usage in Maps/Sets
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Peer peer = (Peer) obj;
        return ipAddress.equals(peer.ipAddress);
    }

    @Override
    public int hashCode() {
        return ipAddress.hashCode();
    }
}
