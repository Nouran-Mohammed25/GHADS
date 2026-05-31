/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Nouran mohammed 220191336
 */


import dao.UserDAO;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import model.User;
import util.AlertHelper;
import util.SessionManager;

public class LoginController {
    
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label errorLabel;
    
    private UserDAO userDAO = new UserDAO();
    
    @FXML
    private void initialize() {
        errorLabel.setVisible(false);
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("الرجاء إدخال اسم المستخدم وكلمة المرور");
            errorLabel.setVisible(true);
            return;
        }
        
        try {
            if (userDAO.validateLogin(username, password)) {
                User user = userDAO.getUserByUsername(username);
                SessionManager.getInstance().login(user);
                
                
                if ("ADMIN".equals(user.getRole())) {
                    openAdminDashboard();
                } else {
                    openCoordinatorDashboard();
                }
            } else {
                errorLabel.setText("اسم المستخدم أو كلمة المرور غير صحيحة");
                errorLabel.setVisible(true);
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "حدث خطأ أثناء محاولة تسجيل الدخول: " + e.getMessage());
        }
    }
    
    private void openAdminDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/AdminDashboard.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/light.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("GHADS - لوحة تحكم المدير");
            stage.setMaximized(true);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في فتح لوحة التحكم: " + e.getMessage());
        }
    }
    
    private void openCoordinatorDashboard() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/CoordinatorDashboard.fxml"));
            Stage stage = (Stage) loginButton.getScene().getWindow();
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/light.css").toExternalForm());
            stage.setScene(scene);
            stage.setTitle("GHADS - لوحة تحكم المنسق");
            stage.setMaximized(true);
            stage.show();
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في فتح لوحة التحكم: " + e.getMessage());
        }
    }
}
