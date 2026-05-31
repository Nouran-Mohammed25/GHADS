/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Nouran mohammed 220191336
 */


import dao.AidDistributionDAO;
import dao.OrganizationDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.AidDistribution;
import model.Organization;
import util.AlertHelper;

public class AidDistributionController {
    
    @FXML private TableView<AidDistribution> distributionTable;
    @FXML private TableColumn<AidDistribution, Integer> colId;
    @FXML private TableColumn<AidDistribution, String> colFamilyName;
    @FXML private TableColumn<AidDistribution, String> colOrganizationName;
    @FXML private TableColumn<AidDistribution, String> colUserName;
    @FXML private TableColumn<AidDistribution, String> colAidType;
    @FXML private TableColumn<AidDistribution, String> colDistributionDate;
    @FXML private TableColumn<AidDistribution, String> colNotes;
    
    @FXML private ComboBox<Organization> orgFilterCombo;
    
    private AidDistributionDAO aidDAO = new AidDistributionDAO();
    private OrganizationDAO orgDAO = new OrganizationDAO();
    private ObservableList<AidDistribution> distributionList = FXCollections.observableArrayList();
    private ObservableList<Organization> orgList = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
        setupTableColumns();
        loadOrganizations();
        loadAllDistributions();
        
        orgFilterCombo.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                filterByOrganization();
            }
        });
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFamilyName.setCellValueFactory(new PropertyValueFactory<>("familyName"));
        colOrganizationName.setCellValueFactory(new PropertyValueFactory<>("organizationName"));
        colUserName.setCellValueFactory(new PropertyValueFactory<>("userName"));
        colAidType.setCellValueFactory(new PropertyValueFactory<>("aidType"));
        colDistributionDate.setCellValueFactory(new PropertyValueFactory<>("distributionDate"));
        colNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));
    }
    
    private void loadOrganizations() {
        try {
            orgList.clear();
            orgList.addAll(orgDAO.getAllOrganizations());
            
            Organization allOrgs = new Organization();
            allOrgs.setId(0);
            allOrgs.setName("جميع المنظمات");
            orgList.add(0, allOrgs);
            
            orgFilterCombo.setItems(orgList);
            orgFilterCombo.setValue(allOrgs);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private void loadAllDistributions() {
        try {
            distributionList.clear();
            distributionList.addAll(aidDAO.getAllDistributions());
            distributionTable.setItems(distributionList);
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحميل التوزيعات: " + e.getMessage());
        }
    }
    
    @FXML
    private void filterByOrganization() {
        Organization selected = orgFilterCombo.getValue();
        if (selected == null || selected.getId() == 0) {
            loadAllDistributions();
            return;
        }
        
        try {
            distributionList.clear();
            distributionList.addAll(aidDAO.getDistributionsByOrganization(selected.getId()));
            distributionTable.setItems(distributionList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void refresh() {
        if (orgFilterCombo.getValue() != null && orgFilterCombo.getValue().getId() != 0) {
            filterByOrganization();
        } else {
            loadAllDistributions();
        }
    }
}
