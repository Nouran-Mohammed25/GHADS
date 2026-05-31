/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Nouran mohammed 220191336
 */


import dao.OrganizationDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Organization;
import util.AlertHelper;
import util.Validator;

public class OrganizationController {
    
    @FXML private TableView<Organization> orgTable;
    @FXML private TableColumn<Organization, Integer> colId;
    @FXML private TableColumn<Organization, String> colName;
    @FXML private TableColumn<Organization, String> colType;
    @FXML private TableColumn<Organization, String> colContact;
    
    @FXML private TextField nameField;
    @FXML private TextField typeField;
    @FXML private TextField contactField;
    @FXML private TextField searchField;
    
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button resetButton;
    @FXML private Button refreshButton;
    
    private OrganizationDAO orgDAO = new OrganizationDAO();
    private ObservableList<Organization> orgList = FXCollections.observableArrayList();
    private Organization selectedOrg;
    
    @FXML
    private void initialize() {
        setupTableColumns();
        loadOrganizations();
        setupTableSelection();
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactInfo"));
    }
    
    private void setupTableSelection() {
        orgTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectedOrg = newVal;
                nameField.setText(selectedOrg.getName());
                typeField.setText(selectedOrg.getType());
                contactField.setText(selectedOrg.getContactInfo());
                addButton.setDisable(true);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });
    }
    
    private void loadOrganizations() {
        try {
            orgList.clear();
            orgList.addAll(orgDAO.getAllOrganizations());
            orgTable.setItems(orgList);
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحميل المنظمات: " + e.getMessage());
        }
    }
    
    @FXML
    private void addOrganization() {
        if (!validateForm()) return;
        
        try {
            Organization org = new Organization();
            org.setName(nameField.getText().trim());
            org.setType(typeField.getText().trim());
            org.setContactInfo(contactField.getText().trim());
            
            if (!orgDAO.isNameUnique(org.getName(), 0)) {
                AlertHelper.showError("خطأ", "اسم المنظمة موجود مسبقاً");
                return;
            }
            
            orgDAO.addOrganization(org);
            AlertHelper.showInfo("نجاح", "تمت إضافة المنظمة بنجاح");
            resetForm();
            loadOrganizations();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في إضافة المنظمة: " + e.getMessage());
        }
    }
    
    @FXML
    private void updateOrganization() {
        if (selectedOrg == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار منظمة للتعديل");
            return;
        }
        
        if (!validateForm()) return;
        
        try {
            selectedOrg.setName(nameField.getText().trim());
            selectedOrg.setType(typeField.getText().trim());
            selectedOrg.setContactInfo(contactField.getText().trim());
            
            if (!orgDAO.isNameUnique(selectedOrg.getName(), selectedOrg.getId())) {
                AlertHelper.showError("خطأ", "اسم المنظمة موجود مسبقاً");
                return;
            }
            
            orgDAO.updateOrganization(selectedOrg);
            AlertHelper.showInfo("نجاح", "تم تعديل المنظمة بنجاح");
            resetForm();
            loadOrganizations();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تعديل المنظمة: " + e.getMessage());
        }
    }
    
    @FXML
    private void deleteOrganization() {
        if (selectedOrg == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار منظمة للحذف");
            return;
        }
        
        if (AlertHelper.showConfirmation("تأكيد الحذف", "هل أنت متأكد من حذف المنظمة: " + selectedOrg.getName() + "؟")) {
            try {
                orgDAO.deleteOrganization(selectedOrg.getId());
                AlertHelper.showInfo("نجاح", "تم حذف المنظمة بنجاح");
                resetForm();
                loadOrganizations();
            } catch (Exception e) {
                e.printStackTrace();
                AlertHelper.showError("خطأ", "فشل في حذف المنظمة: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void resetForm() {
        nameField.clear();
        typeField.clear();
        contactField.clear();
        selectedOrg = null;
        addButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        orgTable.getSelectionModel().clearSelection();
    }
    
    @FXML
    private void refresh() {
        loadOrganizations();
        resetForm();
    }
    
    @FXML
    private void search() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadOrganizations();
            return;
        }
        
        ObservableList<Organization> filtered = orgList.filtered(org ->
            org.getName().toLowerCase().contains(keyword) ||
            org.getType().toLowerCase().contains(keyword)
        );
        orgTable.setItems(filtered);
    }
    
    private boolean validateForm() {
        if (!Validator.isNotEmpty(nameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال اسم المنظمة");
            return false;
        }
        if (!Validator.isNotEmpty(typeField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال نوع المنظمة");
            return false;
        }
        if (!Validator.isNotEmpty(contactField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال معلومات الاتصال");
            return false;
        }
        return true;
    }
}
