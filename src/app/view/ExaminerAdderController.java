/* Decompiler 25ms, total 331ms, lines 88 */
package app.view;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

import app.FundusMain;
import app.tools.Tools;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class ExaminerAdderController {
   @FXML
   private TextField userNom;
   @FXML
   private TextField userPrenom;
   @FXML
   private TextField userPass;
   @FXML
   private TextField userPseudo;
   
   private FundusMain main;
   
   @FXML
   private Button add;
   private Stage stage;

   public void setStage(Stage stg) {
      this.stage = stg;
   }
   
   public void setMain(FundusMain  fm) {
	   this.main=fm;
   }

   public void initialize() {
      Node[] nodes= {userNom, userPrenom,userPseudo, userPass};
      Tools.addNavigation(nodes);
   }

   @FXML
   public void addUser() {
	   	Path path = Paths.get(main.getLoginFilePath());
	   	
	    String loginData = userNom.getText().trim()+"&"+userPrenom.getText().trim()+"&"+userPseudo.getText().trim()+"&"+userPass.getText().trim()+"/";
	    
	    if(Files.exists(path)) {
	    	try {
				Files.writeString(path, loginData, StandardOpenOption.APPEND);
				Tools.showEphemereText("User added successfully");
			} catch (IOException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				Tools.showEphemereText("Error "+e.getMessage());
			}
	    }
      
         
         this.stage.close();
      

   }

   @FXML
   public void cancel() {
      this.stage.close();
   }
}
