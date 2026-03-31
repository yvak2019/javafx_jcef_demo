package com.example.demo;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.application.Platform;

public class HelloController {
    private static final String DEFAULT_URL = "https://www.example.com";

    @FXML
    private TextField addressField;

    @FXML
    private javafx.scene.control.Label statusLabel;

    private final JcefWindowManager browserWindow = new JcefWindowManager();

    @FXML
    private void initialize() {
        addressField.setText(DEFAULT_URL);
        setStatus("Ready to open a page in JCEF");
    }

    @FXML
    private void onLoadClick() {
        String url = normalizeUrl(addressField.getText());
        addressField.setText(url);
        browserWindow.open(url);
        setStatus("Opened JCEF window: " + url);
    }

    @FXML
    private void onTestHtmlClick() {
        browserWindow.showHtml("""
                <!doctype html>
                <html>
                <body style="font-family: sans-serif; padding: 24px;">
                  <h1>JCEF Test</h1>
                  <p>This HTML was pushed directly from the JavaFX app.</p>
                </body>
                </html>
                """);
        setStatus("Opened JCEF test page");
    }

    @FXML
    private void onOpenDocumentViewerClick() throws java.io.IOException {
        HelloApplication.showDocumentViewer();
    }

    private String normalizeUrl(String rawUrl) {
        String url = rawUrl == null ? "" : rawUrl.trim();
        if (url.isEmpty()) {
            return DEFAULT_URL;
        }
        if (!url.contains("://")) {
            return "https://" + url;
        }
        return url;
    }

    void shutdown() {
        browserWindow.shutdown();
    }

    private void setStatus(String message) {
        Platform.runLater(() -> statusLabel.setText(message));
    }
}
