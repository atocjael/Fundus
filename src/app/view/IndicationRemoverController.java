package app.view;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.controlsfx.control.CheckComboBox;

import app.FundusMain;
import javafx.fxml.FXML;
import javafx.stage.Stage;

public class IndicationRemoverController {
	@FXML
	private CheckComboBox<String> indicationCombo;
	
	private Stage stage;
	
	private FundusMain main;
	
	private Set<String> uniqueIndications= new LinkedHashSet<>();
	
	public void setStage(Stage stg) {
		this.stage=stg;
	}
	
	public void setMain(FundusMain m) {
		this.main=m;
		populateCombo();
	}
	
	public void initialize() {
		
	}
	
	public void populateCombo() {
		Path path = Paths.get(main.getIndicationsFilePath());
        if (!Files.exists(path)) {
            return;
        }

        try {
            String existingContent = Files.readString(path).trim();
            uniqueIndications.clear();
            if (!existingContent.isBlank()) {
                Arrays.stream(existingContent.split(","))
                      .map(String::trim)
                      .filter(s -> !s.isEmpty())
                      .forEach(uniqueIndications::add);
            }

            this.indicationCombo.getItems().addAll(uniqueIndications);

        } catch (IOException e) {
            e.printStackTrace();
        }
	}
	
	@FXML
	public void removeIndications() {
		
		List<String> toRemove=indicationCombo.getCheckModel().getCheckedItems();
		
		if(toRemove.isEmpty()) {
			return;
		}
		
		Path path = Paths.get(main.getIndicationsFilePath());
		
		try {
			uniqueIndications.removeAll(toRemove);
	        String finalIndications = String.join(", ", uniqueIndications);
	        Files.writeString(path, finalIndications);

	        this.stage.close();

	     } catch (IOException e) {
	         e.printStackTrace();
	     }
	}
	
	@FXML
	public void cancelRemoval() {
		stage.close();
	}

}
