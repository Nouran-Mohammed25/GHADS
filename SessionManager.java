/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Nouran mohammed 220191336
 */

import model.User;

public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    private int currentOrganizationId;
    
    private SessionManager() {}
    
    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public void login(User user) {
        this.currentUser = user;
        if (user.getOrganizationId() != null) {
            this.currentOrganizationId = user.getOrganizationId();
        }
    }
    
    public void logout() {
        this.currentUser = null;
        this.currentOrganizationId = 0;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public boolean isAdmin() {
        return currentUser != null && "ADMIN".equals(currentUser.getRole());
    }
    
    public boolean isCoordinator() {
        return currentUser != null && "COORDINATOR".equals(currentUser.getRole());
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public int getCurrentOrganizationId() {
        return currentOrganizationId;
    }
}
