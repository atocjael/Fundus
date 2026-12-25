package app.view;

import javafx.fxml.FXML;
import javafx.scene.control.ProgressBar;

public class AppPreloaderController {
	   @FXML
	   private ProgressBar progress;
	  

	   public void initialize() {
	   }

	   public void setProgressP(double doub) {
	      this.progress.setProgress(doub);
	   }
}