package org.file.transfer.controller;

import org.file.transfer.model.Peer;
import org.file.transfer.model.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private Peer connectedPeer;

    private SessionManager() {
    }

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
            System.out.println("SessionManager initialized.");
        }
        return instance;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setConnectedPeer(Peer peer) {
        this.connectedPeer = peer;
    }

    public Peer getConnectedPeer() {
        return connectedPeer;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public void logout() {
        currentUser = null;
        connectedPeer = null;
    }
}
