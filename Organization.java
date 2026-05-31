/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author Nouran mohammed 220191336
 */


public class Organization {
    private int id;
    private String name;
    private String type;
    private String contactInfo;
    
    public Organization() {}
    
    public Organization(int id, String name, String type, String contactInfo) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.contactInfo = contactInfo;
    }
    
    public int getId() { 
        return id; 
    }
    public void setId(int id) { 
        this.id = id; 
    }
    public String getName() { 
        return name; 
    }
    public void setName(String name) { 
        this.name = name;
    }
    public String getType() {
        return type; 
    }
    public void setType(String type) {
        this.type = type; 
    }
    public String getContactInfo() { 
        return contactInfo;
    }
    public void setContactInfo(String contactInfo) {
        this.contactInfo = contactInfo; 
    }
}
