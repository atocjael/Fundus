package app.tools;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Calendar;

import app.FundusMain;
import javafx.animation.PauseTransition;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

public class Tools {
	public static FundusMain main;
	public static void createLoginFile() {
	    // Définition du chemin du fichier sur le disque C:
		Path path = Paths.get(System.getProperty("user.home"), "Fundus", "loginFile.txt");
	    String loginData = "Test_Nom&Test_Prenom&test&1111/";
	   
	    
	    main.setLoginFilePath(path.toString());
	    // Vérifie si le fichier n'existe pas déjà
	    if (!Files.exists(path)) {
	        try {
	        	 Files.createDirectories(path.getParent());
	            // Crée le fichier vide
	        	Files.writeString(path, loginData);
	        	
	        } catch (IOException e) {
	            System.err.println("Erreur lors de la création du fichier : " + e.getMessage());
	            // Note : Sous Windows, écrire directement à la racine du C:\ nécessite souvent des droits d'administrateur
	            e.printStackTrace();
	        }
	    } else {
	        System.out.println("Le fichier loginFile.txt existe déjà.");
	    }
	}
	
	public static void createIndicationsFile() {
	    // Définition du chemin du fichier sur le disque C:
		Path path = Paths.get(System.getProperty("user.home"), "Fundus/fundusIndication.txt");
	    String loginData = "Exploration, Diabetes, Arterial Hypertention, Intracranial hypertension, BAV, Bilan pre therapetique, Ajouter une indication";
	    main.setIndicationFilePath(path.toString());
	    // Vérifie si le fichier n'existe pas déjà
	    if (!Files.exists(path)) {
	        try {
	            // Crée le fichier vide
	        	Files.writeString(path, loginData);
	        	
	        } catch (IOException e) {
	            System.err.println("Erreur lors de la création du fichier : " + e.getMessage());
	            // Note : Sous Windows, écrire directement à la racine du C:\ nécessite souvent des droits d'administrateur
	            e.printStackTrace();
	        }
	    } else {
	        System.out.println("Le fichier loginFile.txt existe déjà.");
	    }
	}
	
	 public static void addNavigation(Node[] nodes) {
		 for(int i=0; i<nodes.length; i++) {
			 var a = i;
			nodes[i].setOnKeyPressed((e)->{
				if (e.getCode().equals(KeyCode.DOWN)) {
			          if(a<nodes.length-1) {      
			        	  nodes[a+1].requestFocus();
			          }else {
			        	  nodes[0].requestFocus();
			          }
			    }
			});
			
		 }
	 }
   
	 
	  public static String creerDocument(String pseudo, String type) {
	      String timeStam = (new SimpleDateFormat("dd-MM-yy")).format(Calendar.getInstance().getTime());
	      String dossier = main.getCreancesPath();
	      File ventef = new File(dossier + File.separator + type + File.separator + timeStam);
	      if (!ventef.exists()) {
	         ventef.mkdirs();
	      }
	      
	   

	      String path = ventef.getAbsolutePath();
	      String var10000 = type.toLowerCase();
	      String fname = var10000 + "_" + pseudo;
	      String timeStamp = (new SimpleDateFormat("HH_mm_ss")).format(Calendar.getInstance().getTime());
	      String finalPath = path + File.separator + fname + "_" + timeStamp + ".docx";
	      return finalPath;
	   }
	  
	  
	  public static String creerDocument(String pseudo) {
	      String timeStam = (new SimpleDateFormat("dd-MM-yy")).format(Calendar.getInstance().getTime());
	      String dossier = main.getCreancesPath();
	      File ventef = new File(dossier + File.separator + timeStam);
	      if (!ventef.exists()) {
	         ventef.mkdirs();
	      }
	      
	   

	      String path = ventef.getAbsolutePath();
	      String fname = pseudo;
	      String timeStamp = (new SimpleDateFormat("HH_mm_ss")).format(Calendar.getInstance().getTime());
	      String finalPath = path + File.separator + fname + "_" + timeStamp + ".docx";
	      return finalPath;
	   }
	  
	  
	  public static void showAlert(String titre, String info, String type) {
		   Alert alert = null;
		   
		   if(type.equals("info")) {
			   alert= new Alert(AlertType.INFORMATION);
		   }else if(type.equals("error")){
			   alert= new Alert(AlertType.ERROR);
		   }
		   
		   if(alert==null) {
			   return;
		   }
		   
		   alert.setHeaderText(titre);
		   alert.setContentText(info);
		   
		   alert.showAndWait();
		  
	   }
	  
	  public static void showEphemereText(String str) {
	      Label label = main.getSmsController().getEphemLabel();
	      label.setWrapText(true);
	      label.setText(str);
	      label.setTextFill(Color.WHITE);
	      Stage stage = new Stage();
	      Scene scene = main.getSmsScene();
	      stage.setScene(scene);
	      stage.initStyle(StageStyle.UNDECORATED);
	      stage.initStyle(StageStyle.TRANSPARENT);
	      Rectangle2D bounds = Screen.getPrimary().getBounds();
	      Double w = bounds.getWidth();
	      Double h = bounds.getHeight();
	      stage.setX(w - 310.0D);
	      stage.setY(h - 180.0D);
	      stage.show();
	      PauseTransition wait = new PauseTransition(Duration.seconds(3.0D));
	      wait.setOnFinished((e) -> {
	         stage.close();
	      });
	      wait.play();
	   }

}
