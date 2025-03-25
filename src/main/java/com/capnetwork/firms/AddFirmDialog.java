package com.capnetwork.firms;

import com.capnetwork.ui.CareerArea;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import java.util.Arrays;
import java.util.List;

public class AddFirmDialog extends Dialog<Firm> {
    public AddFirmDialog() {
        setTitle("Add New Firm");
        
        // Create the form grid
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20));

        // Existing firms dropdown
        ComboBox<String> existingFirmsCombo = new ComboBox<>();
        existingFirmsCombo.getItems().addAll(
            // Investment Banks
            "Goldman Sachs", "Morgan Stanley", "JPMorgan", "Bank of America",
            "Citigroup", "Credit Suisse", "Deutsche Bank", "UBS",
            "Barclays", "Wells Fargo", "RBC", "Evercore",
            "Lazard", "Rothschild", "Jefferies", "Nomura",
            
            // Consulting Firms
            "McKinsey & Company", "Boston Consulting Group", "Bain & Company",
            "Deloitte", "PwC", "EY", "KPMG", "Accenture",
            "Oliver Wyman", "Roland Berger", "L.E.K. Consulting",
            "A.T. Kearney", "Strategy&", "AlixPartners"
        );
        existingFirmsCombo.setPromptText("Select an existing firm or enter a new one");
        existingFirmsCombo.setEditable(true);

        // Basic firm information
        TextField websiteField = new TextField();
        ComboBox<CareerArea> areaCombo = new ComboBox<>();
        areaCombo.getItems().addAll(CareerArea.values());
        areaCombo.setValue(CareerArea.INVESTMENT_BANKING); // Default to IB
        
        grid.addRow(0, new Label("Firm Name:"), existingFirmsCombo);
        grid.addRow(1, new Label("Website:"), websiteField);
        grid.addRow(2, new Label("Career Area:"), areaCombo);

        getDialogPane().setContent(grid);
        getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        setResultConverter(buttonType -> {
            if (buttonType == ButtonType.OK) {
                String name = existingFirmsCombo.getValue();
                String website = websiteField.getText().trim();
                CareerArea area = areaCombo.getValue();

                if (name == null || name.isEmpty() || website.isEmpty() || area == null) {
                    return null;
                }

                if (area == CareerArea.INVESTMENT_BANKING) {
                    Bank bank = new Bank(name, "New York", website); // Default to NY
                    // Set default divisions for investment banks
                    bank.setDivisions(Arrays.asList(
                        "Investment Banking",
                        "Global Markets",
                        "Asset Management",
                        "Research"
                    ));
                    bank.setProductGroups(Arrays.asList(
                        "M&A",
                        "ECM",
                        "DCM",
                        "Leveraged Finance"
                    ));
                    bank.setCoverageGroups(Arrays.asList(
                        "Financial Institutions",
                        "Technology",
                        "Healthcare",
                        "Industrials"
                    ));
                    bank.setHasAssetManagement(true);
                    bank.setHasResearch(true);
                    bank.setHasSalesTrading(true);
                    return bank;
                } else {
                    ConsultingFirm firm = new ConsultingFirm(name, "New York", website); // Default to NY
                    // Set default practice areas for consulting firms
                    firm.setPracticeAreas(Arrays.asList(
                        "Strategy",
                        "Operations",
                        "Digital",
                        "Organization"
                    ));
                    firm.setIndustries(Arrays.asList(
                        "Financial Services",
                        "Technology",
                        "Healthcare",
                        "Consumer"
                    ));
                    firm.setInterviewFormat("Case Interview");
                    firm.setHasStrategyConsulting(true);
                    firm.setHasTechnologyConsulting(true);
                    return firm;
                }
            }
            return null;
        });
    }
} 