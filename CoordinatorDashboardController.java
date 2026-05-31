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
import dao.OrganizationDAO;
import dao.UserDAO;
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

public class CoordinatorDashboardController {
    
    @FXML private BorderPane mainPane;
    @FXML private Label welcomeLabel;
    @FXML private Label totalFamiliesLabel;
    @FXML private Label familiesServedLabel;
    @FXML private Label familiesNotServedLabel;
    
    private FamilyDAO familyDAO = new FamilyDAO();
    private int organizationId;
    
    @FXML
    private void initialize() {
        User currentUser = SessionManager.getInstance().getCurrentUser();
        welcomeLabel.setText("مرحباً، " + currentUser.getFullName());
        organizationId = SessionManager.getInstance().getCurrentOrganizationId();
        loadDashboardStats();
    }
    
    private void loadDashboardStats() {
        try {
            int totalFamilies = familyDAO.getTotalFamilies();
            int familiesServed = familyDAO.getFamiliesServedByOrganization(organizationId);
            int familiesNotServed = totalFamilies - familiesServed;
            
            totalFamiliesLabel.setText(String.valueOf(totalFamilies));
            familiesServedLabel.setText(String.valueOf(familiesServed));
            familiesNotServedLabel.setText(String.valueOf(familiesNotServed));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void showFamilies() {
        loadView("/view/FamilyManagement.fxml");
    }
    
    @FXML
    private void showAidDistribution() {
        loadView("/view/AidDistributionForm.fxml");
    }
    
    @FXML
    private void showProfile() {
        loadView("/view/ProfileView.fxml");
    }
    
    @FXML
    private void showChangePassword() {
        loadView("/view/ChangePassword.fxml");
    }
    
    @FXML
    private void showAbout() {
        AlertHelper.showAboutDialog();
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
    
    private void loadView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            mainPane.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في تحميل الصفحة: " + e.getMessage());
        }
    }
}