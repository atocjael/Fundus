package app.view;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.LinkedHashSet;
import java.util.Set;

import app.FundusMain;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class IndicationAdderController {

    @FXML
    private Button addButton;

    @FXML
    private TextField indicationField;

    @FXML
    private Button saveBtn;
    
    @FXML
    private TextArea indicationArea;
    
    private FundusMain main;
    
    private Stage stage; 
    
    public void setMain(FundusMain fm) {
    	this.main=fm;
    }
    
    public void setStage(Stage stg) {
    	 this.stage=stg;
    }
    
    
    public void initialize() {
    	this.saveBtn.disableProperty().bind(this.indicationArea.textProperty().isEmpty()); // le btn s qctive s il y a klkchose ds l ara
    }
    
    @FXML
    public void addIndicationToArea() {
        String indicText = this.indicationField.getText().trim();
        
        if (!indicText.isBlank()) {
            String currentText = this.indicationArea.getText();
            
            if (currentText.isBlank()) {
                this.indicationArea.setText(indicText);
            } else {
                this.indicationArea.setText(currentText + "\n" + indicText);
            }
            
            this.indicationField.clear(); 
        }
    }

    
    @FXML
    public void saveNewIndications() {
        String indications = this.indicationArea.getText().trim();
        if (indications.isBlank()) {
            return;
        }

        Path path = Paths.get(main.getIndicationsFilePath());
        if (!Files.exists(path)) {
            return;
        }

        try {
            String existingContent = Files.readString(path).trim();
            Set<String> uniqueIndications = new LinkedHashSet<>();

            // Parse existing items and exclude the trailing placeholder
            if (!existingContent.isBlank()) {
                for (String item : existingContent.split(",")) {
                    String cleaned = item.trim();
                    if (!cleaned.isEmpty() && !cleaned.equalsIgnoreCase("Add an indication")) {
                        uniqueIndications.add(cleaned);
                    }
                }
            }

            // Add new indications from the text area
            for (String line : indications.split("\\R")) { // \\R handles \n and \r\n
                String cleaned = line.trim();
                if (!cleaned.isEmpty()) {
                    uniqueIndications.add(cleaned);
                }
            }

            // Re-append the trailing placeholder at the end
            uniqueIndications.add("Add an indication"); // Or "Add an indication"

            String finalIndications = String.join(", ", uniqueIndications);
            Files.writeString(path, finalIndications);

            this.stage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    public void cancelIndicationAdd() {
    	this.stage.close();
    }



}
