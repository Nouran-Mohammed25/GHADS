/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author Nouran mohammed 220191336
 */


import dao.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import model.User;
import util.AlertHelper;
import util.SessionManager;

public class AdminDashboardController {
    
    @FXML private BorderPane mainPane;
    @FXML private Label totalOrgsLabel;
    @FXML private Label totalUsersLabel;
    @FXML private Label totalFamiliesLabel;
    @FXML private Label familiesServedLabel;
    @FXML private Label familiesNotServedLabel;
    @FXML private Label welcomeLabel;
    
    private OrganizationDAO orgDAO = new OrganizationDAO();
    private UserDAO userDAO = new UserDAO();
    private FamilyDAO familyDAO = new FamilyDAO();
    
    @FXML
    private void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        welcomeLabel.setText("welcome" + currentUser.getFullName());
        loadDashboardStats();
    }
    
    private void loadDashboardStats() {
        try {
            totalOrgsLabel.setText(String.valueOf(orgDAO.getAllOrganizations().size()));
            totalUsersLabel.setText(String.valueOf(userDAO.getAllUsers().size()));
            totalFamiliesLabel.setText(String.valueOf(familyDAO.getTotalFamilies()));
            familiesServedLabel.setText(String.valueOf(familyDAO.getFamiliesServedCount()));
            int notServed = familyDAO.getTotalFamilies() - familyDAO.getFamiliesServedCount();
            familiesNotServedLabel.setText(String.valueOf(notServed));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void showOrganizations() {
        loadView("/view/OrganizationManagement.fxml");
    }
    
    @FXML
    private void showUsers() {
        System.out.println("جاري تحميل المستخدمين....");
        loadView("/view/UserController.fxml");
    }
    
    @FXML
    private void showFamilies() {
        loadView("/view/FamilyManagement.fxml");
    }
    
    @FXML
    private void showAidDistributions() {
        loadView("/view/AidDistributionView.fxml");
    }
    
    @FXML
    private void showChangePassword() {
        loadView("/view/ChangePassword.fxml");
    }
    
    @FXML
    private void logout() {
        if (AlertHelper.showConfirmation("تسجيل خروج", "هل أنت متأكد من رغبتك في تسجيل الخروج؟")) {
            SessionManager.getInstance().logout();
            try {
                Parent root = FXMLLoader.load(getClass().getResource("/view/Login.fxml"));
                Stage stage = (Stage) mainPane.getScene().getWindow();
                Scene scene = new Scene(root);
                scene.getStylesheets().add(getClass().getResource("/css/light.css").toExternalForm());
                stage.setScene(scene);
                stage.setMaximized(false);
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void showAbout() {
    AlertHelper.showAboutDialog();
    }
    

    
    
private void loadView(String fxmlPath) {
    try {
        System.out.println("جاري تحميل: " + fxmlPath);
        Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
        mainPane.setCenter(view);
        System.out.println("تم تحميل: " + fxmlPath + " بنجاح");
    } catch (Exception e) {
        System.out.println("فشل تحميل: " + fxmlPath);
        System.out.println("الخطأ: " + e.getMessage());
        e.printStackTrace();
        AlertHelper.showError("خطأ", "فشل في تحميل الصفحة: " + e.getMessage());
    }
}
}
