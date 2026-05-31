/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Nouran mohammed 220191336
 */


import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

public class Validator {
    
    public static boolean isNotEmpty(TextField textField) {
        return textField.getText() != null && !textField.getText().trim().isEmpty();
    }
    
    public static boolean isNotEmpty(ComboBox<?> comboBox) {
        return comboBox.getValue() != null;
    }
    
    public static boolean isNotEmpty(DatePicker datePicker) {
        return datePicker.getValue() != null;
    }
    
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return email.matches("^[A-Za-z0-9+_.-]+@(.+)$");
    }
    
    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 8;
    }
    
    public static boolean isValidNationalId(String nationalId) {
        return nationalId != null && nationalId.matches("\\d{9}");
    }
    
    public static boolean isValidPhone(String phone) {
        return phone != null && phone.matches("\\d{10,12}");
    }
}
