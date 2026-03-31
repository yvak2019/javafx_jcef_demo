package com.example.demo;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;

public class HelloApplication extends Application {
    private static Stage primaryStage;
    private static HelloController homeController;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        FXMLLoader loader = createLoader("hello-view.fxml");
        Scene scene = new Scene(loader.load(), 1200, 800);
        homeController = loader.getController();
        stage.setTitle("JCEF Demo");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (homeController != null) {
            homeController.shutdown();
        }
    }

    static void showHome() throws IOException {
        FXMLLoader loader = createLoader("hello-view.fxml");
        Parent root = loader.load();
        HelloController loadedController = loader.getController();
        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root, 1200, 800));
        } else {
            primaryStage.getScene().setRoot(root);
        }
        primaryStage.setTitle("JCEF Demo");
        homeController = loadedController;
    }

    static void showDocumentViewer() throws IOException {
        Parent root = loadRoot("document-view.fxml");
        if (primaryStage.getScene() == null) {
            primaryStage.setScene(new Scene(root, 1200, 800));
        } else {
            primaryStage.getScene().setRoot(root);
        }
        primaryStage.setTitle("Document Viewer");
    }

    private static Parent loadRoot(String fxmlName) throws IOException {
        return createLoader(fxmlName).load();
    }

    private static FXMLLoader createLoader(String fxmlName) throws IOException {
        URL fxmlUrl = HelloApplication.class.getResource("/com/example/demo/" + fxmlName);
        if (fxmlUrl == null) {
            File fallbackFile = new File("src/main/resources/com/example/demo/" + fxmlName);
            if (fallbackFile.isFile()) {
                fxmlUrl = fallbackFile.toURI().toURL();
            }
        }
        if (fxmlUrl == null) {
            throw new IllegalStateException("Missing FXML resource: /com/example/demo/" + fxmlName);
        }
        return new FXMLLoader(fxmlUrl);
    }
}
