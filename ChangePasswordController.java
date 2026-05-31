/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author nouran mohammed 220191336
 */


import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import model.User;
import util.AlertHelper;
import util.SessionManager;
import util.Validator;

public class ChangePasswordController {
    
    @FXML private PasswordField currentPasswordField;
    @FXML private PasswordField newPasswordField;
    @FXML private PasswordField confirmPasswordField;
    
    private UserDAO userDAO = new UserDAO();
    
    @FXML
    private void changePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        User currentUser = SessionManager.getInstance().getCurrentUser();
        
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            AlertHelper.showError("خطأ", "الرجاء ملء جميع الحقول");
            return;
        }
        
        if (!currentPassword.equals(currentUser.getPassword())) {
            AlertHelper.showError("خطأ", "كلمة المرور الحالية غير صحيحة");
            return;
        }
        
        if (!Validator.isValidPassword(newPassword)) {
            AlertHelper.showError("خطأ", "كلمة المرور الجديدة يجب أن تكون 8 أحرف على الأقل");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            AlertHelper.showError("خطأ", "كلمة المرور الجديدة وتأكيدها غير متطابقين");
            return;
        }
        
        try {
            userDAO.updatePassword(currentUser.getId(), newPassword);
            currentUser.setPassword(newPassword);
            AlertHelper.showInfo("نجاح", "تم تغيير كلمة المرور بنجاح");
            resetForm();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تغيير كلمة المرور: " + e.getMessage());
        }
    }
    
    @FXML
    private void resetForm() {
        currentPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
    }
}
