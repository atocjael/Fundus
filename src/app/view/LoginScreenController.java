/* Decompiler 42ms, total 347ms, lines 117 */
package app.view;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;

import app.FundusMain;
import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

public class LoginScreenController {
   @FXML
   private TextField pseudo;
   @FXML
   private PasswordField password;
   @FXML
   private Button loginB;
   @FXML
   private Label errorLabel;
   private FundusMain exMain;

   public void setMain(FundusMain m) {
      this.exMain = m;
   }
   
   public TextField getPseudo() {
	   return this.pseudo;
   }

   public void initialize() {
      this.loginB.disableProperty().bind(this.pseudo.textProperty().isEmpty());
      this.pseudo.setOnKeyPressed((e) -> {
         if (e.getCode().equals(KeyCode.DOWN)) {
            this.password.requestFocus();
         }

      });
      this.password.setOnKeyPressed((e) -> {
         if (e.getCode().equals(KeyCode.DOWN)) {
            this.loginB.requestFocus();
         }

      });
      this.loginB.setOnKeyPressed((e) -> {
         if (e.getCode().equals(KeyCode.ENTER)) {
            this.loginB.fire();
         }

      });
   }

   @FXML
   public void login() throws SQLException {
       String pseudoV = this.pseudo.getText().trim();
       String passwordV = this.password.getText().trim();
       
       // 1. Vérification si les champs sont vides
       if (pseudoV.isEmpty() || passwordV.isEmpty()) {
    	   this.writeLoginError("Entrer votre pseudo et mot de passe");
           this.password.requestFocus();
           return; 
       }
       
       Path path=Paths.get(exMain.getLoginFilePath());
       
       if (!Files.exists(path)) {
    	   this.writeLoginError("Erreur : Le fichier de connexion est introuvable");
           return;
       }
       
       try {
           String fileContent = Files.readString(path).trim();
           
           String[] users = fileContent.split("/");
           
           boolean loginSuccess = false;
           for (String userRaw : users) {
               String userBlock = userRaw.trim();
               if (userBlock.isEmpty()) continue; // Ignore les blocs vides

               // 4. Découper le bloc de l'utilisateur par '&'
               String[] tokens = userBlock.split("&");
               
               if (tokens.length >= 4) {
                   String filePseudo = tokens[2].trim();     // Le pseudo
                   String filePassword = tokens[3].trim();   // Le mot de passe
                   String identification= tokens[0].trim()+" "+tokens[1].trim();
                   
                   // 5. Vérifier si les identifiants correspondent
                   if (pseudoV.equals(filePseudo) && passwordV.equals(filePassword)) {
                       loginSuccess = true;
                       this.exMain.setUserIdentification(identification);
                       this.pseudo.setText("");
                       this.password.setText("");
                       break; // Utilisateur trouvé, on arrête la boucle
                   }
               }
           }

           // 6. Traitement du résultat de la recherche
           if (loginSuccess) {
               
        	   this.exMain.showFundusScreen();
               this.exMain.setPseudo(pseudoV);
               this.exMain.getAppHomeController().isLogged.set(true);
               this.exMain.getAppHomeController().populateTreeView(exMain.getAppHomeController().getTreeView(), exMain.getCreancesPath());
        	   this.exMain.getAppHomeController().setLoginLabel("Log out");
        	
        	   
           } else {
        	   this.writeLoginError("Pas d'utilisateur avec " + pseudoV + " comme pseudo et le mot de passe indiqué");
               this.pseudo.setText("");
               this.password.setText("");
               this.pseudo.requestFocus();
           }
           
       } catch (IOException e) {
           System.err.println("Erreur de lecture du fichier : " + e.getMessage());
           e.printStackTrace();
       }
   }

   

   public void writeLoginError(String str) {
      this.errorLabel.setText(str);
      PauseTransition wait = new PauseTransition(Duration.seconds(3.0D));
      wait.setOnFinished((e) -> {
         this.errorLabel.setText("");
      });
      wait.play();
   }

   public void clearField() {
      this.pseudo.setText("");
      this.password.setText("");
   }
}
