/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Nouran mohammed 220191336
 */


public class User {
    private int id;
    private String fullName;
    private String username;
    private String password;
    private String email;
    private String role;
    private Integer organizationId;
    private String photoPath;
    
    public User() {}
    
    public User(int id, String fullName, String username, String password, String email, String role, Integer organizationId, String photoPath) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.organizationId = organizationId;
        this.photoPath = photoPath;
    }
    
    
    public int getId() {
        return id;
    }
    public void setId(int id) { 
        this.id = id;
    }
    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName; 
    }
    public String getUsername() { 
        return username; 
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPassword() {
        return password; 
    }
    public void setPassword(String password) {
        this.password = password;
    }
    public String getEmail() {
        return email; 
    }
    public void setEmail(String email) {
        this.email = email;
    }
    public String getRole() {
        return role;
    }
    public void setRole(String role) {
        this.role = role; 
    }
    public Integer getOrganizationId() { 
        return organizationId; 
    }
    public void setOrganizationId(Integer organizationId) { 
        this.organizationId = organizationId; 
    }
    public String getPhotoPath() { 
        return photoPath;
    }
    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath; 
    }
}