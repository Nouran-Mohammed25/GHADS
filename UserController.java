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
import dao.UserDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import model.Organization;
import model.User;
import util.AlertHelper;
import util.SessionManager;
import util.Validator;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

public class UserController {
    
    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> colId;
    @FXML private TableColumn<User, String> colFullName;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;
    @FXML private TableColumn<User, String> colRole;
    @FXML private TableColumn<User, String> colOrgName;
    
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> roleCombo;
    @FXML private ComboBox<Organization> orgCombo;
    @FXML private TextField photoField;
    @FXML private TextField searchField;
    
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button resetButton;
    @FXML private Button refreshButton;
    
    private UserDAO userDAO = new UserDAO();
    private OrganizationDAO orgDAO = new OrganizationDAO();
    private ObservableList<User> userList = FXCollections.observableArrayList();
    private ObservableList<Organization> orgList = FXCollections.observableArrayList();
    private User selectedUser;
    private String selectedPhotoPath;
    
    @FXML
    private void initialize() {
        setupTableColumns();
        loadUsers();
        loadOrganizations();
        setupTableSelection();
        
        roleCombo.setItems(FXCollections.observableArrayList("COORDINATOR"));
        roleCombo.setValue("COORDINATOR");
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colFullName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colRole.setCellValueFactory(new PropertyValueFactory<>("role"));
        colOrgName.setCellValueFactory(cellData -> {
            User user = cellData.getValue();
            if (user.getOrganizationId() != null && user.getOrganizationId() > 0) {
                try {
                    Organization org = orgDAO.getOrganizationById(user.getOrganizationId());
                    return new javafx.beans.property.SimpleStringProperty(org != null ? org.getName() : "");
                } catch (Exception e) {
                    return new javafx.beans.property.SimpleStringProperty("");
                }
            }
            return new javafx.beans.property.SimpleStringProperty("");
        });
    }
    
    private void setupTableSelection() {
        userTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                selectedUser = newVal;
                fullNameField.setText(selectedUser.getFullName());
                usernameField.setText(selectedUser.getUsername());
                emailField.setText(selectedUser.getEmail());
                roleCombo.setValue(selectedUser.getRole());
                
                if (selectedUser.getOrganizationId() != null) {
                    for (Organization org : orgList) {
                        if (org.getId() == selectedUser.getOrganizationId()) {
                            orgCombo.setValue(org);
                            break;
                        }
                    }
                } else {
                    orgCombo.setValue(null);
                }
                
                photoField.setText(selectedUser.getPhotoPath());
                selectedPhotoPath = selectedUser.getPhotoPath();
                passwordField.clear();
                
                addButton.setDisable(true);
                updateButton.setDisable(false);
                deleteButton.setDisable(false);
            }
        });
    }
    
    private void loadUsers() {
        try {
            userList.clear();
            userList.addAll(userDAO.getAllUsers());
            userTable.setItems(userList);
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحميل المستخدمين: " + e.getMessage());
        }
    }
    
    private void loadOrganizations() {
        try {
            orgList.clear();
            orgList.addAll(orgDAO.getAllOrganizations());
            orgCombo.setItems(orgList);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void choosePhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("اختر صورة المستخدم");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            try {
                String uploadDir = "uploads/";
                File dir = new File(uploadDir);
                if (!dir.exists()) dir.mkdirs();
                
                String fileName = System.currentTimeMillis() + "_" + selectedFile.getName();
                Path targetPath = Paths.get(uploadDir + fileName);
                Files.copy(selectedFile.toPath(), targetPath, StandardCopyOption.REPLACE_EXISTING);
                
                selectedPhotoPath = targetPath.toString();
                photoField.setText(selectedPhotoPath);
            } catch (Exception e) {
                e.printStackTrace();
                AlertHelper.showError("خطأ", "فشل في حفظ الصورة: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void addUser() {
        if (!validateForm()) return;
        
        try {
            User user = new User();
            user.setFullName(fullNameField.getText().trim());
            user.setUsername(usernameField.getText().trim());
            user.setPassword(passwordField.getText());
            user.setEmail(emailField.getText().trim());
            user.setRole(roleCombo.getValue());
            
            Organization selectedOrg = orgCombo.getValue();
            user.setOrganizationId(selectedOrg != null ? selectedOrg.getId() : null);
            user.setPhotoPath(selectedPhotoPath);
            
            if (!userDAO.isUsernameUnique(user.getUsername(), 0)) {
                AlertHelper.showError("خطأ", "اسم المستخدم موجود مسبقاً");
                return;
            }
            
            if (!userDAO.isEmailUnique(user.getEmail(), 0)) {
                AlertHelper.showError("خطأ", "البريد الإلكتروني موجود مسبقاً");
                return;
            }
            
            userDAO.addUser(user);
            AlertHelper.showInfo("نجاح", "تمت إضافة المستخدم بنجاح");
            resetForm();
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في إضافة المستخدم: " + e.getMessage());
        }
    }
    
    @FXML
    private void updateUser() {
        if (selectedUser == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار مستخدم للتعديل");
            return;
        }
        
        if (!validateForm()) return;
        
        try {
            selectedUser.setFullName(fullNameField.getText().trim());
            selectedUser.setUsername(usernameField.getText().trim());
            selectedUser.setEmail(emailField.getText().trim());
            selectedUser.setRole(roleCombo.getValue());
            
            Organization selectedOrg = orgCombo.getValue();
            selectedUser.setOrganizationId(selectedOrg != null ? selectedOrg.getId() : null);
            selectedUser.setPhotoPath(selectedPhotoPath);
            
            if (!userDAO.isUsernameUnique(selectedUser.getUsername(), selectedUser.getId())) {
                AlertHelper.showError("خطأ", "اسم المستخدم موجود مسبقاً");
                return;
            }
            
            if (!userDAO.isEmailUnique(selectedUser.getEmail(), selectedUser.getId())) {
                AlertHelper.showError("خطأ", "البريد الإلكتروني موجود مسبقاً");
                return;
            }
            
            userDAO.updateUser(selectedUser);
            AlertHelper.showInfo("نجاح", "تم تعديل المستخدم بنجاح");
            resetForm();
            loadUsers();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تعديل المستخدم: " + e.getMessage());
        }
    }
    
    @FXML
    private void deleteUser() {
        if (selectedUser == null) {
            AlertHelper.showWarning("تنبيه", "الرجاء اختيار مستخدم للحذف");
            return;
        }
        
        if (AlertHelper.showConfirmation("تأكيد الحذف", "هل أنت متأكد من حذف المستخدم: " + selectedUser.getFullName() + "؟")) {
            try {
                userDAO.deleteUser(selectedUser.getId());
                AlertHelper.showInfo("نجاح", "تم حذف المستخدم بنجاح");
                resetForm();
                loadUsers();
            } catch (Exception e) {
                e.printStackTrace();
                AlertHelper.showError("خطأ", "فشل في حذف المستخدم: " + e.getMessage());
            }
        }
    }
    
    @FXML
    private void resetForm() {
        fullNameField.clear();
        usernameField.clear();
        passwordField.clear();
        emailField.clear();
        roleCombo.setValue("COORDINATOR");
        orgCombo.setValue(null);
        photoField.clear();
        selectedPhotoPath = null;
        selectedUser = null;
        addButton.setDisable(false);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
        userTable.getSelectionModel().clearSelection();
    }
    
    @FXML
    private void refresh() {
        loadUsers();
        loadOrganizations();
        resetForm();
    }
    
    @FXML
    private void search() {
        String keyword = searchField.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadUsers();
            return;
        }
        
        ObservableList<User> filtered = userList.filtered(user ->
            user.getFullName().toLowerCase().contains(keyword) ||
            user.getUsername().toLowerCase().contains(keyword) ||
            user.getEmail().toLowerCase().contains(keyword)
        );
        userTable.setItems(filtered);
    }
    
    private boolean validateForm() {
        if (!Validator.isNotEmpty(fullNameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال الاسم الكامل");
            return false;
        }
        if (!Validator.isNotEmpty(usernameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال اسم المستخدم");
            return false;
        }
        if (!Validator.isValidEmail(emailField.getText())) {
            AlertHelper.showError("خطأ", "الرجاء إدخال بريد إلكتروني صحيح");
            return false;
        }
        if (addButton.isDisabled() == false && !Validator.isValidPassword(passwordField.getText())) {
            AlertHelper.showError("خطأ", "كلمة المرور يجب أن تكون 8 أحرف على الأقل");
            return false;
        }
        if (roleCombo.getValue() == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار الدور");
            return false;
        }
        if ("COORDINATOR".equals(roleCombo.getValue()) && orgCombo.getValue() == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار المنظمة للمنسق");
            return false;
        }
        return true;
    }
}
