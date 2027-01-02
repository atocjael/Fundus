package app;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.spire.doc.Document;
import com.spire.doc.FileFormat;

import app.tools.Tools;
import app.view.AppHomeController;
import app.view.ExamenConclusionController;
import app.view.ExaminerAdderController;
import app.view.FundusController;
import app.view.IndicationAdderController;
import app.view.IndicationRemoverController;
import app.view.LoginScreenController;
import app.view.MessageEphemereController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.application.Preloader.ProgressNotification;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class FundusMain extends Application {

	private String creancesPath;
	private StackPane panePrincipale;
	private Stage stagePrincipale;
	private Scene scenePrincipale;
	private AppHomeController appHomeController;
	private VBox loginPane;
	private Scene smsScene;
	private MessageEphemereController smsController;
	private LoginScreenController loginController;
	private Stage smsStage;
	private FundusController fundusController;
	private String userIdentification;
	private String loginFilePath;
	private String indicationPath;
	private String pseudo;
	
	public void setLoginFilePath(String str) {
		this.loginFilePath=str;
	}
	
	public String getLoginFilePath() {
		return this.loginFilePath;
	}

	public void setUserIdentification(String str) {
		this.userIdentification=str;
	}
	
	public String getUserIdentification() {
		return this.userIdentification;
	}

	public String getCreancesPath() {return this.creancesPath;}
	 public Scene getSmsScene() {
	      return this.smsScene;
	   }

	   public Stage getSmsStage() {
	      return this.smsStage;
	   }

	   public MessageEphemereController getSmsController() {
	      return this.smsController;
	   }
	   
	   public VBox getLoginPane() { return this.loginPane; }
	
	public void init() {
		Tools.main=this;
	    try {
	       
	        for(int i=0; i<10; i++) {
	        	this.notifyPreloader(new ProgressNotification(0.05D*i));
	        }
	        prepareDocs();
	        this.notifyPreloader(new ProgressNotification(0.5D));
	        Tools.createLoginFile();
	        Tools.createIndicationsFile();
	        this.notifyPreloader(new ProgressNotification(0.8D));
	        this.creerDossier();
	        this.notifyPreloader(new ProgressNotification(1.0D));
	        System.out.println("L'application a été initialisée avec succès !");

	    } catch (Exception e) {
	    	
	        System.err.println("Échec critique lors de l'initialisation de l'application : " + e.getMessage());
	        e.printStackTrace();
	    }
	}

	@Override
	public void start(Stage primaryStage) {
		Tools.main=this;
	    FXMLLoader loader = new FXMLLoader();
	    loader.setLocation(FundusMain.class.getResource("view/AppHome.fxml"));

	    try {
	        // Chargement de l'interface principale
	        StackPane regHome = loader.load();
	        this.panePrincipale = regHome;
	        this.stagePrincipale = primaryStage;
	        
	        // Initialisation de la scène
	        this.scenePrincipale = new Scene(this.panePrincipale);
	        scenePrincipale.getStylesheets().add(
	        	    FundusMain.class.getResource("sources/modern-fundus.css").toExternalForm()
	        	);

	        this.setLoginPane();
	        
	        // Configuration du contrôleur
	        this.appHomeController = loader.getController();
	        this.appHomeController.setMain(this);
	        this.appHomeController.setCentralPane(this.loginPane);
	        
	        
	        // Configuration de la fenêtre (Icône, Titre, Scène)
	        primaryStage.getIcons().add(new Image(FundusMain.class.getResourceAsStream("images/owenoptilogo.png")));
	        primaryStage.setScene(this.scenePrincipale);
	        primaryStage.setTitle("Owen Opti - Fundoscopy Assistant");
	        
	        // Gestion du mode plein écran (Maximized) ajusté aux dimensions de l'écran
	        Screen screen = Screen.getPrimary();
	        Rectangle2D bounds = screen.getVisualBounds();
	        this.stagePrincipale.setWidth(bounds.getWidth());
	        this.stagePrincipale.setHeight(bounds.getHeight());
	        this.stagePrincipale.setX(bounds.getMinX());
	        this.stagePrincipale.setY(bounds.getMinY());
	        this.stagePrincipale.setMaximized(true);
	        
	        this.stagePrincipale.setOnCloseRequest((e)->{
	        	if(this.fundusController!=null) {
	        		if(fundusController.isPatientInfoCompleted()) {
	        			this.fundusController.finishCompletion(e);
	        		}
	        		
	        	}
	        });
	        
	        
	        
	        // Affichage de la fenêtre
	        primaryStage.show();

	        // Correction : Exécuter le lookup CSS après le rendu complet de la fenêtre
	        Platform.runLater(() -> {
	            if (this.appHomeController.getSplitPane() != null) {
	                Node divider = this.appHomeController.getSplitPane().lookup(".split-pane-divider");
	                if (divider != null) {
	                    divider.setStyle("-fx-background-color: transparent;");
	                }
	            }
	            
	            this.appHomeController.login();
	        });

	        // Chargement des fonctionnalités SMS
	        this.smsFxml();
	        
	    } catch (IOException e) {
	        System.err.println("Erreur lors du chargement de l'interface graphique : " + e.getMessage());
	        e.printStackTrace();
	    }
	}


	public void setLoginPane() throws IOException {
	      FXMLLoader loader = new FXMLLoader();
	      loader.setLocation(FundusMain.class.getResource("view/LoginScreen.fxml"));
	      this.loginPane = (VBox)loader.load();
	      this.loginController = (LoginScreenController)loader.getController();
	      this.loginController.setMain(this);
	   }


	public static void main(String[] args) {
	      System.setProperty("javafx.preloader", AppPrealoder.class.getCanonicalName());
	     // com.spire.doc.license.LicenseProvider.setLicenseKey("duIBAG6l4vG0VUr71xrrX30I6wRlVkoHXpDpKTANYVLnScihOUGkKPHQuyapjiokk13JS2cdtrrBOpQSfdVAyiwQcJxs62SfFrZdJ+crjxC51dxIInrwMSUMuWthiBymlteTGQ5ROVFGcpUEOpKVumGAA/nxRbKuR+9Oop0Srn9n7q3xD1+6ndSy6dV+QmpTgAE04Qp7fZdu13OB22O8a1yf4VAi8NtgSr3BhUz/mUnb1IMdrNYVVLMawKwabIX05qJlVCfIwBuVgyK9EbikftnIy+7P3RruO89G2lVRBy83QWPieLvEW+aHIPcONxlAek+pExFEsajMAr8Wzbtohg8Sf7QbeMKwuBMFyhN/6ghcVqeNKYFAaX7q9ZHm2ekEd6QTdYCAWyit7p1LaQBh8aH6jGSqxT1grKZ6Q1/3v3wctFV5owy/l1DSNCNz8g6rNg7BclGEB+cGHfeNVtn0DNQqJ5SgySTzvPnvuu59PLguA7RlMuacwyHym8e+GV1znphJGpYEjuGF1Barc8h4nw7DqRMv57nONJTk8UXtLRlrA0Ds/8VqtfWHV3XobPAtq0FN3Py1ByQTiG1QtBBV9VoLV8lx2SR6RnmL/pdHANl43k+FpS2+FK/6aun0tFJICWFEnPo+y6kScuL5dxEGOI2KugqaWp45mwMEJhiZzu1gOH5KONhVg1mX/BUbRz7rGZQH7XtbWNIyB53aWqdmEeZHjffdFxFUslQWMZwOazjytC6CjiystiFNjwitzFzi/rCpAXqED04ZQKWy12MiCBe/vexcYAT6BfaMxNc23J3phJrQmRRItPWfXIyypGIiYHYOaL3FPCska2DbI1xcqVfQ02IPDxlos6DqRAU9bWyR8sUb/V5kJdbqrfDeU07evxLow7gMvtbdUiX/JojwSv8En7ECfeOw5vvUUR1hP85XY6uERwyTlto67syRm+WjZ1ApYgOWKq3ING5uzC+DZyQDymZcwjz3hf6nZW0ev5WKlbxwm7oW28HvNoew3TxzJ8VuUNN6IVnAyz1D717fd9WVWJ5VGvD8RIHXlXEsPmUcP1NPAVLuJWdN0u4W504y0BdweJnZH6Ith4Axe0DplRFmuOIffQgSulkkc+tS/nVLTAf2emzpAmfnf+OpThB+sUVJUniuj+ThYksZJT6f1+EcjVTFCSH/O073XURiKMgaza8x2P55QcDQabVC8lUS9hw8ZW90QgcLzBK0EMBTJtIgpWJcJg6AElhbGknRuzqtHYTmMjWWJrQTklGD9rWOWuHXWfwG52vko2GbKmXfE/9aLbXgywPQ+MPf5oEsDgBIQW+uOmOhBowr0c2GGymyRZInobd418M+qleinl41LvxSPAklryUVr3nmlVf8oHS480qNItH0o1R7VmEss/xY6g+IB/3xwVP5oG6SD5gwt2/jjcH8BcyXdj2AfhSijRAnVMg4H8xgbNVXwag1CrLOi4n5o42rc/O1NGjgOM7aP/Y9nvchpD6vnqdx9tTxNER5dPx1DGyfSGKwDmBNXwj+v6b6Pymvhn8ctcW5VYBdMg==");
	      launch(args);
	   }
	
	
	public void prepareDocs() {
	    String systemDrive = System.getenv("SystemDrive");
	    if (systemDrive == null) {
	        systemDrive = "C:"; // Valeur par défaut si la variable d'environnement n'est pas définie
	    }
	    
	    File rashotDir = new File(systemDrive + File.separator + "Ph");
	    if (!rashotDir.exists()) {
	        rashotDir.mkdirs();
	    }
	    
	    File f = new File(rashotDir, "test.docx");
	    
	    // Utilisation du try-with-resources pour s'assurer que le flux de ressources est bien fermé
	    try (InputStream prepare = FundusMain.class.getResourceAsStream("sources/prepare.docx")) {
	        if (prepare == null) {
	            System.err.println("Erreur : Le fichier ressource 'sources/prepare.docx' est introuvable.");
	            return;
	        }
	        
	        Document doc = new Document(prepare, FileFormat.Docx_2013);
	        doc.saveToFile(f.getAbsolutePath());
	        
	        // Fermeture explicite du document Spire.Doc pour libérer le fichier test.docx
	        doc.close(); 
	        
	    } catch (IOException e) {
	        e.printStackTrace();
	    }

	    // Suppression propre du fichier et du dossier
	    if (f.exists()) {
	        boolean fileDeleted = f.delete();
	        if (!fileDeleted) {
	            System.err.println("Impossible de supprimer le fichier, il est peut-être encore utilisé.");
	        }
	    }
	    
	    if (rashotDir.exists()) {
	        boolean dirDeleted = rashotDir.delete();
	        if (!dirDeleted) {
	            System.err.println("Impossible de supprimer le dossier car il n'est pas vide ou est verrouillé.");
	        }
	    }
	}
	
	

	public void creerDossier() {
	    String userHome = System.getProperty("user.home");
	    
	    // 2. Détecter si le dossier "Bureau" ou "Desktop" existe pour éviter les erreurs de langue
	    Path desktopPath = Paths.get(userHome, "Desktop");
	    if (!Files.exists(desktopPath)) {
	        desktopPath = Paths.get(userHome, "Bureau"); // Alternative pour les Windows en français
	    }
	    
	    // 3. Si aucun des deux n'est trouvé, on se rabat par sécurité sur user.home directement
	    if (!Files.exists(desktopPath)) {
	        desktopPath = Paths.get(userHome);
	    }

	    // 4. Définir le chemin final vers le dossier "CREANCES"
	    File dossier = desktopPath.resolve("FUNDUS_PROTOCOLS").toFile();

	    // 5. Créer le dossier s'il n'existe pas
	    if (!dossier.exists()) {
	        boolean cree = dossier.mkdirs();
	        if (!cree) {
	            System.err.println("Impossible de créer le dossier CREANCES.");
	        }
	    }

	    // 6. Stocker le chemin absolu dans la variable d'instance
	    this.creancesPath = dossier.getAbsolutePath();
	}
	
	 public void smsFxml() throws IOException {
	      FXMLLoader loader = new FXMLLoader();
	      loader.setLocation(FundusMain.class.getResource("view/MessageEphemere.fxml"));
	      VBox sPane = (VBox)loader.load();
	      this.smsScene = new Scene(sPane);
	      this.smsScene.setFill(Color.TRANSPARENT);
	      this.smsController = (MessageEphemereController)loader.getController();
	   }


	public void showFundusScreen() {
		FXMLLoader loader = new FXMLLoader();
		loader.setLocation(FundusMain.class.getResource("view/Fundus.fxml"));

		 try {
			 StackPane box = (StackPane)loader.load();
			 this.getAppHomeController().setCentralPane(box);
			 FundusController fcontroller=(FundusController)loader.getController();
			 fcontroller.setMain(this);
			 this.fundusController=fcontroller;
		 } catch (IOException var3) {
		     var3.printStackTrace();
		}

	}
	
	public void showExamConclusion() {
		FXMLLoader loader = new FXMLLoader();
	    loader.setLocation(FundusMain.class.getResource("view/ExamConclusion.fxml"));

	    try {
	        VBox hPane = (VBox)loader.load();
	        Scene hScene = new Scene(hPane);
	        Stage stage = new Stage();
	        stage.setScene(hScene);
	        stage.initOwner(this.stagePrincipale);
	        stage.initStyle(StageStyle.UNDECORATED);
	        stage.initModality(Modality.WINDOW_MODAL);
	        stage.setTitle("Owex-R - Conclusion et Recommendations");
	        ExamenConclusionController controller= (ExamenConclusionController )loader.getController();
	        
	        controller.setMain(this);
	        controller.setExaminateur(this.userIdentification);
	        controller.setStage(stage);
	        controller.focusBtn();
	        stage.showAndWait();
	     } catch (IOException var6) {
	        var6.printStackTrace();
	     }
		
	}


	public void setPseudo(String p) {
	      this.pseudo = p;
	}

	public AppHomeController getAppHomeController() {
		return this.appHomeController;
	}


	public Stage getStagePrincipale() {
		return this.stagePrincipale;
	}
	
	public FundusController getFundusController() {
		   return this.fundusController;
	}

	public LoginScreenController getLoginController() {
		// TODO Auto-generated method stub
		return loginController;
	}
	
	 public void showUserAdder() {
	      FXMLLoader loader = new FXMLLoader();
	      loader.setLocation(FundusMain.class.getResource("view/ExaminerAdder.fxml"));

	      try {
	         VBox tPane = (VBox)loader.load();
	         Scene timeScene = new Scene(tPane);
	         Stage stage = new Stage();
	         stage.setScene(timeScene);
	         stage.initOwner(this.stagePrincipale);
	         ExaminerAdderController controller = (ExaminerAdderController)loader.getController();
	         controller.setStage(stage);
	         controller.setMain(this);
	         
	         stage.setTitle("Owen Fundus - Add user");
	         stage.showAndWait();
	      } catch (IOException var6) {
	         var6.printStackTrace();
	      }

	   }

	public void setIndicationFilePath(String string) {
		this.indicationPath=string;
		
	}
	
	public String getIndicationsFilePath() {
		return this.indicationPath;
	}

	public void showIndicationAdder() {
	    FXMLLoader loader = new FXMLLoader(FundusMain.class.getResource("view/IndicationAdder.fxml"));

	    try {
	        VBox tPane = loader.load();
	        Scene scene = new Scene(tPane);
	        
	        Stage stage = new Stage();
	        stage.setScene(scene);
	        stage.initOwner(this.stagePrincipale);
	        stage.initModality(Modality.WINDOW_MODAL); // Blocks clicks on the main window until closed
	        stage.setTitle("Owen Fundus - Add indications");

	        IndicationAdderController controller = loader.getController();
	        controller.setStage(stage);
	        controller.setMain(this);

	        stage.showAndWait();

	        this.getFundusController().chargeIndication();

	    } catch (IOException e) {
	        e.printStackTrace();
	    }
	}

	public void showIndicationRemover() {
		 FXMLLoader loader = new FXMLLoader(FundusMain.class.getResource("view/IndicationsRemover.fxml"));

		    try {
		        VBox tPane = loader.load();
		        Scene scene = new Scene(tPane);
		        
		        Stage stage = new Stage();
		        stage.setScene(scene);
		        stage.initOwner(this.stagePrincipale);
		        stage.initModality(Modality.WINDOW_MODAL); // Blocks clicks on the main window until closed
		        stage.setTitle("Owen Fundus - Add indications");

		        IndicationRemoverController controller = loader.getController();
		        controller.setMain(this);
		        controller.setStage(stage);
		        

		        stage.showAndWait();

		        this.getFundusController().chargeIndication();

		    } catch (IOException e) {
		        e.printStackTrace();
		    }
		
	}



}
