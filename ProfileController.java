/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author nouran mohammed 220191336
 */

import dao.OrganizationDAO;
import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.Circle;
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

public class ProfileController {
    
    @FXML private Circle profileImage;
    @FXML private TextField fullNameField;
    @FXML private TextField usernameField;
    @FXML private TextField emailField;
    @FXML private TextField roleField;
    @FXML private TextField orgField;
    
    private UserDAO userDAO = new UserDAO();
    private OrganizationDAO orgDAO = new OrganizationDAO();
    private User currentUser;
    private String selectedPhotoPath;
    
    @FXML
    private void initialize() {
        loadProfile();
    }
    
    private void loadProfile() {
        currentUser = SessionManager.getInstance().getCurrentUser();
        
        fullNameField.setText(currentUser.getFullName());
        usernameField.setText(currentUser.getUsername());
        emailField.setText(currentUser.getEmail());
        roleField.setText("ADMIN".equals(currentUser.getRole()) ? "مدير النظام" : "منسق");
        
        if (currentUser.getOrganizationId() != null) {
            try {
                Organization org = orgDAO.getOrganizationById(currentUser.getOrganizationId());
                orgField.setText(org != null ? org.getName() : "غير محدد");
            } catch (Exception e) {
                orgField.setText("غير محدد");
            }
        } else {
            orgField.setText("مدير النظام");
        }
        
        
        if (currentUser.getPhotoPath() != null && !currentUser.getPhotoPath().isEmpty()) {
            try {
                File file = new File(currentUser.getPhotoPath());
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString());
                    profileImage.setFill(new ImagePattern(image));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        selectedPhotoPath = currentUser.getPhotoPath();
    }
    
@FXML
private void choosePhoto() {
    FileChooser fileChooser = new FileChooser();
    fileChooser.setTitle("اختر صورة شخصية");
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
            
          
            Image image = new Image(selectedFile.toURI().toString());
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(160);
            imageView.setFitHeight(160);
            imageView.setClip(new Circle(80, 80, 80));
            
            
            profileImage.setFill(new ImagePattern(image));
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في حفظ الصورة: " + e.getMessage());
        }
    }
}
    
    @FXML
    private void updateProfile() {
        if (!Validator.isNotEmpty(fullNameField)) {
            AlertHelper.showError("خطأ", "الرجاء إدخال الاسم الكامل");
            return;
        }
        
        if (!Validator.isValidEmail(emailField.getText())) {
            AlertHelper.showError("خطأ", "الرجاء إدخال بريد إلكتروني صحيح");
            return;
        }
        
        try {
            currentUser.setFullName(fullNameField.getText().trim());
            currentUser.setEmail(emailField.getText().trim());
            currentUser.setPhotoPath(selectedPhotoPath);
            
            userDAO.updateUser(currentUser);
            AlertHelper.showInfo("نجاح", "تم تحديث الملف الشخصي بنجاح");
            
            
            SessionManager.getInstance().login(currentUser);
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحديث الملف الشخصي: " + e.getMessage());
        }
    }
    
    @FXML
    private void refresh() {
        loadProfile();
    }
}
