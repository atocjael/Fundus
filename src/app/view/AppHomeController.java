package app.view;

import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

import app.FundusMain;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;

public class AppHomeController {

    @FXML
    private BorderPane borderPane;

    @FXML
    private TreeView<String> folderTree;

    @FXML
    private Label loginLabel;

    @FXML
    private Label productLabel;

    @FXML
    private StackPane stack;
    
    @FXML
    private SplitPane splitPane;
    
    private FundusMain main;
    
    private boolean logged= false;
    
    @FXML
    private Menu users, fundus, help;
    
    BooleanProperty isLogged= new SimpleBooleanProperty();

    private Image folder = new Image(FundusMain.class.getResourceAsStream("images/closedFolder.png"));
    private Image fileGraphic = new Image(FundusMain.class.getResourceAsStream("images/file.png"));
    
    public void setMain(FundusMain fm) {
    	this.main=fm;
    }

	public void setCentralPane(Node n) {
      this.borderPane.setCenter(n);
   }
	
	public SplitPane getSplitPane() {
	      return this.splitPane;
	}
	
	public TreeView<String> getTreeView() {
		return this.folderTree;
	}
	
	public void initialize() {
		isLogged.set(false);
		bindMenu();
		
		
		folderTree.setOnMouseClicked((event) -> {
	         if (event.getClickCount() == 2) {
	            TreeItem<String> item = (TreeItem<String>)this.folderTree.getSelectionModel().getSelectedItem();
	            if (item != null && item.isLeaf()) {
	               String filePath = "";
	               TreeItem<String> parent1 = item.getParent();
	               //TreeItem<String> parent2 = parent1.getParent();
	               String var10000 = this.main.getCreancesPath();
	               filePath = var10000 + "/" + (String)parent1.getValue() + "/" + (String)item.getValue();
	               File file = new File(filePath);
	               System.out.println(filePath);
	               if (file.exists()) {
	                  String absPath = file.getAbsolutePath();
	                  if (Desktop.isDesktopSupported()) {
	                     try {
	                        Desktop.getDesktop().open(new File(absPath));
	                     } catch (IOException var9) {
	                        var9.printStackTrace();
	                     }
	                  }
	               }
	            }
	         }

	      });
		
		
	}
	
	 public void populateTreeView(TreeView<String> tree, String path ) {
	    	System.out.println("populate called");
	        tree.setVisible(true);
	        TreeItem<String>root= new TreeItem<String>();
	        root.getChildren().clear();
	        
	        File f = new File(path);
	        if (f.isDirectory()) {
	           TreeItem<String> lecteur = new TreeItem<String>(f.getName(), new ImageView(this.folder));
	           File[] enfants = f.listFiles();
	           Arrays.sort(enfants, Comparator.comparingLong(File::lastModified).reversed());
	           if (enfants == null) {
	        	   root.getChildren().add(lecteur);
	           } else {
	              File[] var7 = enfants;
	              int var6 = enfants.length;

	              for(int var5 = 0; var5 < var6; ++var5) {
	                 File fil = var7[var5];
	                 TreeItem<String> petit = new TreeItem<String>(fil.getName());
	                 if (fil.isDirectory()) {
	                    lecteur.setGraphic(new ImageView(this.folder));
	                    lecteur.getChildren().add(main.getAppHomeController().findEnfants(fil, petit));
	                 } else {
	                    lecteur.setGraphic(new ImageView(this.fileGraphic));
	                    lecteur.getChildren().add(petit);
	                 }
	              }

	              lecteur.setExpanded(true);
	              root.getChildren().add(lecteur);
	           }
	        }

	        root.setExpanded(true);
	        tree.setRoot(root);
	        tree.setShowRoot(false);
	    }

	  public TreeItem<String> findEnfants(File file, TreeItem<String> node) {
	      node.setGraphic(new ImageView(this.folder));
	      File[] childs = file.listFiles();
	      Arrays.sort(childs, Comparator.comparingLong(File::lastModified).reversed());
	      if (childs != null) {
	         File[] var7 = childs;
	         int var6 = childs.length;

	         for(int var5 = 0; var5 < var6; ++var5) {
	            File f = var7[var5];
	            TreeItem<String> ppetit = new TreeItem<String>(f.getName());
	            if (f.isDirectory()) {
	               ppetit.setGraphic(new ImageView(this.folder));
	               node.getChildren().add(this.findEnfants(f, ppetit));
	            } else {
	               ppetit.setGraphic(new ImageView(this.fileGraphic));
	               node.getChildren().add(ppetit);
	            }
	         }
	      }

	      return node;
	   }

	public void setLoginLabel(String str) {
		this.loginLabel.setText(str);
		if(logged) {
			logged=false;
		}else {
			logged=true;
		}
	}
	
	
	public void logout() {
		this.main.getFundusController().finishCompletionLogout();
		this.main.getAppHomeController().getTreeView().getRoot().getChildren().clear();
		this.main.getAppHomeController().setCentralPane(main.getLoginPane());
		this.setLoginLabel("Log in");
		this.main.setUserIdentification("");
		this.main.getLoginController().getPseudo().requestFocus();
	}
	
	public void login() {
		this.main.getLoginController().getPseudo().requestFocus();
	}
	
	@FXML
	public void loginLabelClick() {
		if(logged) {
			this.logout();
		}else {
			this.login();
		}
	}
	
	@FXML
	public void showUserAdder() {
		this.main.showUserAdder();
	}
	
	@FXML
	public void showIndicationAdder() {
		this.main.showIndicationAdder();
	}
	
	@FXML
	public void showIndicationRemover() {
		this.main.showIndicationRemover();
	}
	
	public void bindMenu() {
		users.disableProperty().bind(isLogged.not());
		fundus.disableProperty().bind(isLogged.not());
		help.disableProperty().bind(isLogged.not());
	}

}
