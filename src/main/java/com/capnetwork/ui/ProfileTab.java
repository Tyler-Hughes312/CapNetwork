package com.capnetwork.ui;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.*;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import java.util.prefs.Preferences;
import java.util.Map;
import java.util.HashMap;

public class ProfileTab extends Tab {
    private static final String PREF_NODE = "com.capnetwork.profile";
    private static ProfileTab instance;
    private Preferences prefs;
    private Map<String, TextField> fieldMap;
    private VBox mainContent;
    private CareerArea selectedCareerArea;
    
    private ProfileTab() {
        setText("Profile");
        setClosable(false);
        
        prefs = Preferences.userRoot().node(PREF_NODE);
        fieldMap = new HashMap<>();
        
        mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        mainContent.setStyle("-fx-background-color: transparent;");
        
        // Create profile sections
        VBox personalInfo = createPersonalInfoSection();
        VBox careerInfo = createCareerInfoSection();
        VBox educationInfo = createEducationSection();
        
        // Add save button
        Button saveButton = new Button("Save Profile");
        saveButton.setMaxWidth(Double.MAX_VALUE);
        saveButton.setStyle("-fx-background-color: #0099ff; -fx-text-fill: white;");
        saveButton.setOnAction(e -> saveProfile());
        
        mainContent.getChildren().addAll(personalInfo, careerInfo, educationInfo, saveButton);
        setContent(mainContent);
        
        // Load saved profile data
        loadProfile();
    }

    public static ProfileTab getInstance() {
        if (instance == null) {
            instance = new ProfileTab();
        }
        return instance;
    }
    
    private VBox createPersonalInfoSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: #2a2a2a; -fx-border-radius: 5;");
        
        Label title = new Label("Personal Information");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        // Add personal info fields
        addField(grid, "Name", "name", 0);
        addField(grid, "Email", "email", 1);
        addField(grid, "Phone", "phone", 2);
        addField(grid, "Location", "location", 3);
        
        section.getChildren().addAll(title, grid);
        return section;
    }
    
    private VBox createCareerInfoSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: #2a2a2a; -fx-border-radius: 5;");
        
        Label title = new Label("Career Information");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        // Add career info fields
        addField(grid, "Current Role", "currentRole", 0);
        addField(grid, "Company", "company", 1);
        addField(grid, "Years of Experience", "experience", 2);
        
        // Add career area selection
        Label careerAreaLabel = new Label("Career Area:");
        careerAreaLabel.setStyle("-fx-text-fill: white;");
        
        ComboBox<CareerArea> careerAreaCombo = new ComboBox<>();
        careerAreaCombo.getItems().addAll(CareerArea.values());
        careerAreaCombo.setValue(CareerArea.INVESTMENT_BANKING);
        careerAreaCombo.setOnAction(e -> selectedCareerArea = careerAreaCombo.getValue());
        
        grid.addRow(3, careerAreaLabel, careerAreaCombo);
        
        section.getChildren().addAll(title, grid);
        return section;
    }
    
    private VBox createEducationSection() {
        VBox section = new VBox(10);
        section.setPadding(new Insets(10));
        section.setStyle("-fx-background-color: #2a2a2a; -fx-border-radius: 5;");
        
        Label title = new Label("Education");
        title.setStyle("-fx-font-size: 16; -fx-font-weight: bold; -fx-text-fill: white;");
        
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        
        // Add education fields
        addField(grid, "University", "university", 0);
        addField(grid, "Degree", "degree", 1);
        addField(grid, "Major", "major", 2);
        addField(grid, "Graduation Year", "graduationYear", 3);
        
        section.getChildren().addAll(title, grid);
        return section;
    }
    
    private void addField(GridPane grid, String label, String key, int row) {
        Label fieldLabel = new Label(label + ":");
        fieldLabel.setStyle("-fx-text-fill: white;");
        
        TextField field = new TextField();
        field.setStyle("-fx-background-color: #333333; -fx-text-fill: white;");
        fieldMap.put(key, field);
        
        grid.addRow(row, fieldLabel, field);
    }
    
    private void saveProfile() {
        // Save all field values
        for (Map.Entry<String, TextField> entry : fieldMap.entrySet()) {
            prefs.put(entry.getKey(), entry.getValue().getText());
        }
        
        // Save career area
        if (selectedCareerArea != null) {
            prefs.put("careerArea", selectedCareerArea.name());
        }
        
        // Show success message
        showAlert("Success", "Profile saved successfully!");
    }
    
    private void loadProfile() {
        // Load all field values
        for (Map.Entry<String, TextField> entry : fieldMap.entrySet()) {
            String value = prefs.get(entry.getKey(), "");
            entry.getValue().setText(value);
        }
        
        // Load career area
        String careerAreaStr = prefs.get("careerArea", CareerArea.INVESTMENT_BANKING.name());
        selectedCareerArea = CareerArea.valueOf(careerAreaStr);
    }
    
    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    // Getters for profile data
    public String getName() {
        return fieldMap.get("name").getText();
    }
    
    public String getEmail() {
        return fieldMap.get("email").getText();
    }
    
    public String getPhone() {
        return fieldMap.get("phone").getText();
    }
    
    public String getLocation() {
        return fieldMap.get("location").getText();
    }
    
    public String getCurrentRole() {
        return fieldMap.get("currentRole").getText();
    }
    
    public String getCompany() {
        return fieldMap.get("company").getText();
    }
    
    public String getExperience() {
        return fieldMap.get("experience").getText();
    }
    
    public CareerArea getCareerArea() {
        return selectedCareerArea;
    }
    
    public String getUniversity() {
        return fieldMap.get("university").getText();
    }
    
    public String getDegree() {
        return fieldMap.get("degree").getText();
    }
    
    public String getMajor() {
        return fieldMap.get("major").getText();
    }
    
    public String getGraduationYear() {
        return fieldMap.get("graduationYear").getText();
    }
} 