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

public class AidDistribution {
    private int id;
    private int familyId;
    private int organizationId;
    private int userId;
    private String aidType;
    private LocalDate distributionDate;
    private String notes;
    private String familyName;
    private String organizationName;
    private String userName;
    
    public AidDistribution() {}
    
    
    public int getId() { 
        return id; }
    public void setId(int id) {
        this.id = id; }
    public int getFamilyId() {
        return familyId; }
    public void setFamilyId(int familyId) { 
        this.familyId = familyId; }
    public int getOrganizationId() {
        return organizationId; }
    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId; }
    public int getUserId() { 
        return userId; }
    public void setUserId(int userId) { 
        this.userId = userId; }
    public String getAidType() { 
        return aidType; }
    public void setAidType(String aidType) {
        this.aidType = aidType; }
    public LocalDate getDistributionDate() {
        return distributionDate; }
    public void setDistributionDate(LocalDate distributionDate) { 
        this.distributionDate = distributionDate; }
    public String getNotes() { 
        return notes; }
    public void setNotes(String notes) { 
        this.notes = notes; }
    public String getFamilyName() { 
        return familyName; }
    public void setFamilyName(String familyName) { 
        this.familyName = familyName; }
    public String getOrganizationName() { 
        return organizationName; }
    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName; }
    public String getUserName() {
        return userName; }
    public void setUserName(String userName) { 
        this.userName = userName; }
}