/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

/**
 *
 * @author Nouran mohammed 220191336
 */




import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigManager {
    private static ConfigManager instance;
    private Properties properties;
    
    private ConfigManager() {
        properties = new Properties();
        
       
        try {
            
            InputStream input = getClass().getClassLoader().getResourceAsStream("db.properties");
            if (input != null) {
                properties.load(input);
                System.out.println("✅ تم تحميل db.properties بنجاح");
                input.close();
                return;
            }
        } catch (IOException e) {
            System.out.println("الطريقة 1 فشلت: " + e.getMessage());
        }
        
        try {
            
            InputStream input = new java.io.FileInputStream("src/resources/db.properties");
            properties.load(input);
            System.out.println("✅ تم تحميل db.properties من src/resources");
            input.close();
            return;
        } catch (IOException e) {
            System.out.println("الطريقة 2 فشلت: " + e.getMessage());
        }
        
        try {
           
            InputStream input = new java.io.FileInputStream("resources/db.properties");
            properties.load(input);
            System.out.println("✅ تم تحميل db.properties من resources");
            input.close();
            return;
        } catch (IOException e) {
            System.out.println("الطريقة 3 فشلت: " + e.getMessage());
        }
        
        System.out.println("❌ Sorry, unable to find db.properties");
    }
    
    public static ConfigManager getInstance() {
        if (instance == null) {
            instance = new ConfigManager();
        }
        return instance;
    }
    
    public String get(String key) {
        return properties.getProperty(key);
    }
}