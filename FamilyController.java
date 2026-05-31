/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Nouran mohammed 220191336
 */


import dao.FamilyDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.Family;
import util.AlertHelper;
import util.Validator;

public class FamilyController {
    
    @FXML private TableView<Family> familyTable;
    @FXML private TableColumn<Family, Integer> colId;
    @FXML private TableColumn<Family, String> colNationalId;
    @FXML private TableColumn<Family, String> colName;
    @FXML private TableColumn<Family, String> colHeadName;
    @FXML private TableColumn<Family, String> colPhone;
    @FXML private TableColumn<Family, String> colVulnerability;
    
    @FXML private TextField nationalIdField;
    @FXML private TextField nameField;
    @FXML private TextField headNameField;
    @FXML private TextField phoneField;
    @FXML private TextField addressField;
    @FXML private ComboBox<String> vulnerabilityCombo;
    @FXML private TextField searchField;
    
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button resetButton;
    @FXML private Button refreshButton;
    
    private FamilyDAO familyDAO = new FamilyDAO();
    private ObservableList<Family> familyList = FXCollections.observableArrayList();
    private Family selectedFamily;
    
    @FXML
    private void initialize() {
        setupTableColumns();
        loadFamilies();
        setupTableSelection();
        
        vulnerabilityCombo.setItems(FXCollections.observableArrayList("HIGH", "MEDIUM", "LOW"));
        vulnerabilityCombo.setValue("MEDIUM");
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colHeadName.setCellValueFactory(new PropertyValueFactory<>("headName"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colVulnerability.setCellValueFactory(new PropertyValueFactory<>("vulnerabilityLevel"));
    }
    
    private void setupTableSelection() {
        familyTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectedFamily = newVal;
                nationalIdField.setText(selectedFamily.getNationalId());
                nameField.setText(selectedFamily.getName());
                headNameField.setText(selectedFamily.getHeadName());
                phoneField.setText(selectedFamily.getPhone());
                addressField.setText(selectedFamily.getAddress());
                vulnerabilityCombo.setValue(selectedFamily.getVulnerabilityLevel());
                
                addButton.setDisable(true);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });
    }
    
    private void loadFamilies() {
        try {
            familyList.clear();
            familyList.addAll(familyDAO.getAllFamilies());
            familyTable.setItems(familyList);
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحميل العائلات: " + e.getMessage());
        }
    }
    
    @FXML
    private void addFamily() {
        if (!validateForm()) return;
        
        try {
            if (familyDAO.existsByNationalId(nationalIdField.getText().trim())) {
                AlertHelper.showError("خطأ", "الرقم القومي موجود مسبقاً");
                return;
            }
            
            Family family = new Family();
            family.setNationalId(nationalIdField.getText().trim());
            family.setName(nameField.getText().trim());
            family.setHeadName(headNameField.getText().trim());
            family.setPhone(phoneField.getText().trim());
            family.setAddress(addressField.getText().trim());
            family.setVulnerabilityLevel(vulnerabilityCombo.getValue());
            
            familyDAO.addFamily(family);
            AlertHelper.showInfo("نجاح", "تمت إضافة العائلة بنجاح");
            resetForm();
            loadFamilies();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في إضافة العائلة: " + e.getMessage());
        }
    }
    
    @FXML
    private void updateFamily() {
        if (selectedFamily == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار عائلة للتعديل");
            return;
        }
        
        if (!validateForm()) return;
        
        try {
            if (!selectedFamily.getNationalId().equals(nationalIdField.getText().trim()) &&
                familyDAO.existsByNationalId(nationalIdField.getText().trim())) {
                AlertHelper.showError("خطأ", "الرقم القومي موجود مسبقاً");
                return;
            }
            
            selectedFamily.setNationalId(nationalIdField.getText().trim());
            selectedFamily.setName(nameField.getText().trim());
            selectedFamily.setHeadName(headNameField.getText().trim());
            selectedFamily.setPhone(phoneField.getText().trim());
            selectedFamily.setAddress(addressField.getText().trim());
            selectedFamily.setVulnerabilityLevel(vulnerabilityCombo.getValue());
            
            familyDAO.updateFamily(selectedFamily);
            AlertHelper.showInfo("نجاح", "تم تعديل العائلة بنجاح");
            resetForm();
            loadFamilies();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تعديل العائلة: " + e.getMessage());
        }
    }
    
    @FXML
    private void deleteFamily() {
        if (selectedFamily == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار عائلة للحذف");
            return;
        }
        
        if (AlertHelper.showConfirmation("تأكيد الحذف", "هل أنت متأكد من حذف العائلة: " + selectedFamily.getName() + "؟")) {
            try {
                familyDAO.deleteFamily(selectedFamily.getId());
                AlertHelper.showInfo("نجاح", "تم حذف العائلة بنجاح");
                resetForm();
                loadFamilies();
            } catch (Exception e) {
                e.printStackTrace();
                AlertHelper.showError("خطأ", "فشل في حذف العائلة: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void resetForm() {
        nationalIdField.clear();
        nameField.clear();
        headNameField.clear();
        phoneField.clear();
        addressField.clear();
        vulnerabilityCombo.setValue("MEDIUM");
        selectedFamily = null;
        addButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        familyTable.getSelectionModel().clearSelection();
    }
    
    @FXML
    private void refresh() {
        loadFamilies();
        resetForm();
    }
    
    @FXML
    private void search() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadFamilies();
            return;
        }
        
        ObservableList<Family> filtered = familyList.filtered(family ->
            family.getName().toLowerCase().contains(keyword) ||
            family.getNationalId().contains(keyword) ||
            family.getHeadName().toLowerCase().contains(keyword)
        );
        familyTable.setItems(filtered);
    }
    
    private boolean validateForm() {
        if (!Validator.isNotEmpty(nationalIdField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال الرقم القومي");
            return false;
        }
        if (!Validator.isValidNationalId(nationalIdField.getText())) {
            AlertHelper.showError("خطأ", "الرقم القومي يجب أن يتكون من 9 أرقام");
            return false;
        }
        if (!Validator.isNotEmpty(nameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال اسم العائلة");
            return false;
        }
        if (!Validator.isNotEmpty(headNameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال اسم رب العائلة");
            return false;
        }
        if (!Validator.isNotEmpty(phoneField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال رقم الهاتف");
            return false;
        }
        if (vulnerabilityCombo.getValue() == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار مستوى الضعف");
            return false;
        }
        return true;
    }
}
