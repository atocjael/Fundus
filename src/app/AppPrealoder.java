package app;

import java.io.IOException;
import java.io.InputStream;

import app.view.AppPreloaderController;
import javafx.application.Platform;
import javafx.application.Preloader;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class AppPrealoder extends Preloader {

    private VBox rootBox;
    private AppPreloaderController controller;
    private Stage preloaderStage;

    @Override
    public void init() throws IOException {
        FXMLLoader loader = new FXMLLoader(FundusMain.class.getResource("view/AppPreloader.fxml"));
        this.rootBox = loader.load();
        this.controller = loader.getController();
    }

    @Override
    public void start(Stage stage) {
        this.preloaderStage = stage;

        Scene preloaderScene = new Scene(this.rootBox);
        preloaderScene.getStylesheets().add(
            FundusMain.class.getResource("sources/preloader.css").toExternalForm()
        );

        InputStream iconStream = FundusMain.class.getResourceAsStream("images/owenoptilogo.png");
        if (iconStream != null) {
            this.preloaderStage.getIcons().add(new Image(iconStream));
        }
        
        this.preloaderStage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });

        this.preloaderStage.initStyle(StageStyle.UNDECORATED);
        this.preloaderStage.setScene(preloaderScene);
        this.preloaderStage.show();
    }

    @Override
    public void handleApplicationNotification(PreloaderNotification info) {
        if (info instanceof ProgressNotification pn && this.controller != null) {
            this.controller.setProgressP(pn.getProgress());
        }
    }

    @Override
    public void handleStateChangeNotification(StateChangeNotification info) {
        if (info.getType() == StateChangeNotification.Type.BEFORE_START) {
            this.preloaderStage.hide();
        }
    }
}