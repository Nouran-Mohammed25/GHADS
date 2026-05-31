/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author nouran mohammed 220191336
 */


import dao.AidDistributionDAO;
import dao.FamilyDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import model.AidDistribution;
import model.Family;
import util.AlertHelper;
import util.SessionManager;

import java.time.LocalDate;
import java.util.List;

public class AidDistributionFormController {
    
    @FXML private TableView<Family> familyTable;
    @FXML private TableColumn<Family, Integer> colId;
    @FXML private TableColumn<Family, String> colNationalId;
    @FXML private TableColumn<Family, String> colFamilyName;
    @FXML private TableColumn<Family, String> colPhone;
    @FXML private TableColumn<Family, String> colVulnerability;
    
    @FXML private ComboBox<Family> familyCombo;
    @FXML private ComboBox<String> aidTypeCombo;
    @FXML private DatePicker distributionDate;
    @FXML private TextArea notesArea;
    
    private FamilyDAO familyDAO = new FamilyDAO();
    private AidDistributionDAO aidDAO = new AidDistributionDAO();
    private ObservableList<Family> familyList = FXCollections.observableArrayList();
    
    @FXML
    private void initialize() {
        setupTableColumns();
        distributionDate.setValue(LocalDate.now());
        
        aidTypeCombo.setItems(FXCollections.observableArrayList(
            "مواد غذائية", "مواد إيواء", "مساعدة نقدية", "رعاية صحية", "مياه نظيفة"
        ));
    }
    
    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        colFamilyName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colVulnerability.setCellValueFactory(new PropertyValueFactory<>("vulnerabilityLevel"));
        
        familyTable.getSelectionModel().selectedItemProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                familyCombo.setValue(newVal);
            }
        });
        
        familyCombo.valueProperty().addListener((obs, old, newVal) -> {
            if (newVal != null) {
                familyTable.getSelectionModel().select(newVal);
            }
        });
    }
    
    @FXML
    private void searchMostVulnerable() {
        try {
            List<Family> mostVulnerable = familyDAO.getMostVulnerableFirst();
            familyList.clear();
            familyList.addAll(mostVulnerable);
            familyTable.setItems(familyList);
            familyCombo.setItems(familyList);
            
            if (!familyList.isEmpty()) {
                AlertHelper.showInfo("نتيجة البحث", "تم العثور على " + familyList.size() + " عائلة من الأكثر تضرراً");
            } else {
                AlertHelper.showInfo("نتيجة البحث", "لا توجد عائلات مسجلة");
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في البحث: " + e.getMessage());
        }
    }
    
    @FXML
    private void searchNotServed() {
        try {
            List<Family> notServed = familyDAO.getFamiliesNotServed();
            familyList.clear();
            familyList.addAll(notServed);
            familyTable.setItems(familyList);
            familyCombo.setItems(familyList);
            
            if (!familyList.isEmpty()) {
                AlertHelper.showInfo("نتيجة البحث", "تم العثور على " + familyList.size() + " عائلة لم تحصل على مساعدة بعد");
            } else {
                AlertHelper.showInfo("نتيجة البحث", "جميع العائلات حصلت على مساعدة");
            }
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في البحث: " + e.getMessage());
        }
    }
    
    @FXML
    private void saveDistribution() {
        Family selectedFamily = familyCombo.getValue();
        String aidType = aidTypeCombo.getValue();
        LocalDate date = distributionDate.getValue();
        
        if (selectedFamily == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار عائلة");
            return;
        }
        if (aidType == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار نوع المساعدة");
            return;
        }
        if (date == null) {
            AlertHelper.showError("خطأ", "الرجاء اختيار تاريخ التوزيع");
            return;
        }
        
        try {
            // فحص التكرار (Duplicate Check) - الميزة الأهم!
            String vulnerability = selectedFamily.getVulnerabilityLevel();
            
            // إذا كان الضعف HIGH، يسمح دائماً
            if (!"HIGH".equals(vulnerability)) {
                // فحص آخر مساعدة من نفس النوع خلال 30 يوماً
                AidDistribution lastDistribution = aidDAO.getLastDistributionByFamilyAndType(
                    selectedFamily.getId(), aidType, 30);
                
                if (lastDistribution != null) {
                    // عرض تنبيه مفصل كما هو مطلوب
                    Alert alert = new Alert(Alert.AlertType.WARNING);
                    alert.setTitle("منع التكرار");
                    alert.setHeaderText("لا يمكن تسجيل هذه المساعدة!");
                    alert.setContentText(
                        "اسم العائلة: " + selectedFamily.getName() + "\n" +
                        "مستوى الضعف: " + vulnerability + "\n" +
                        "المنظمة المانحة السابقة: " + lastDistribution.getOrganizationName() + "\n" +
                        "تاريخ المساعدة السابقة: " + lastDistribution.getDistributionDate()
                    );
                    alert.showAndWait();
                    return;
                }
            }
            
            // حفظ المساعدة
            AidDistribution ad = new AidDistribution();
            ad.setFamilyId(selectedFamily.getId());
            ad.setOrganizationId(SessionManager.getInstance().getCurrentOrganizationId());
            ad.setUserId(SessionManager.getInstance().getCurrentUser().getId());
            ad.setAidType(aidType);
            ad.setDistributionDate(date);
            ad.setNotes(notesArea.getText());
            
            aidDAO.addAidDistribution(ad);
            AlertHelper.showInfo("نجاح", "تم تسجيل المساعدة بنجاح!");
            resetForm();
            
        } catch (Exception e) {
            e.printStackTrace();
            AlertHelper.showError("خطأ", "فشل في حفظ المساعدة: " + e.getMessage());
        }
    }
    
    @FXML
    private void resetForm() {
        familyCombo.setValue(null);
        aidTypeCombo.setValue(null);
        distributionDate.setValue(LocalDate.now());
        notesArea.clear();
        familyTable.getSelectionModel().clearSelection();
        familyCombo.setItems(null);
        familyList.clear();
    }
}
