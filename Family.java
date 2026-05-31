/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Nouran mohammed 220191336
 */


import java.time.LocalDate;

public class Family {
    private int id;
    private String nationalId;
    private String name;
    private String headName;
    private String phone;
    private String address;
    private String vulnerabilityLevel;
    private LocalDate createdAt;
    
    public Family() {}
    
    public Family(int id, String nationalId, String name, String headName, String phone, String address, String vulnerabilityLevel, LocalDate createdAt) {
        this.id = id;
        this.nationalId = nationalId;
        this.name = name;
        this.headName = headName;
        this.phone = phone;
        this.address = address;
        this.vulnerabilityLevel = vulnerabilityLevel;
        this.createdAt = createdAt;
    }
    
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getNationalId() {
        return nationalId; 
    }
    public void setNationalId(String nationalId) {
        this.nationalId = nationalId;
    }
    public String getName() { 
        return name; 
    }
    public void setName(String name) { 
        this.name = name; 
    }
    public String getHeadName() {
        return headName;
    }
    public void setHeadName(String headName) {
        this.headName = headName; 
    }
    public String getPhone() {
        return phone;
    }
    public void setPhone(String phone) { 
        this.phone = phone; 
    }
    public String getAddress() {
        return address; 
    }
    public void setAddress(String address) {
        this.address = address; 
    }
    public String getVulnerabilityLevel() {
        return vulnerabilityLevel; 
    }
    public void setVulnerabilityLevel(String vulnerabilityLevel) {
        this.vulnerabilityLevel = vulnerabilityLevel;
    }
    public LocalDate getCreatedAt() { 
        return createdAt; 
    }
    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt; 
    }
}