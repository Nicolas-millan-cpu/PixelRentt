package org.example.pixelrent;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class PixelRentApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = PixelRentApplication.class.getResource("/org/example/pixelrent/view/main-view.fxml");
        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load(), 1080, 680);
        stage.setTitle("PixelRent - Gestion de Arriendos");
        stage.setScene(scene);
        stage.show();
    }
}

