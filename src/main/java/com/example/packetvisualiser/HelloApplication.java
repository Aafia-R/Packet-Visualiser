package com.example.packetvisualiser;

import com.example.packetvisualiser.engine.SystemGuardian;
import com.example.packetvisualiser.ui.ViewManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {

    @Override
    public void start(Stage stage) {
        // 1. Check for Admin Privileges (Required for Packet Capture)
        if (!SystemGuardian.isRunAsAdmin()) {
            showErrorAndExit("Admin Rights Required",
                    "This app needs to access your network card.\n\n" +
                            "Please close the app, right-click the icon, and select 'Run as Administrator'.");
            return;
        }

        // 2. Check for Npcap Driver
        if (!SystemGuardian.isNpcapAvailable()) {
            boolean install = showConfirm("Driver Missing",
                    "The Npcap driver is missing. This is needed to 'see' network packets.\n\n" +
                            "Would you like to launch the installer now?");

            if (install) {
                SystemGuardian.launchNpcapInstaller();
            }
            System.exit(0);
            return;
        }

        // 3. Check for optional database files
        if (getClass().getResourceAsStream("/data/locations.csv") == null) {
            showWarning("Database Missing",
                    "GeoIP database (locations.csv) was not found.\n\n" +
                    "Geographic mapping and city-level location will be disabled.\n" +
                    "Download from: https://lite.ip2location.com");
        }
        if (getClass().getResourceAsStream("/data/risk.csv") == null) {
            showWarning("Database Missing",
                    "Security risk database (risk.csv) was not found.\n\n" +
                    "IP risk assessment will be limited.\n" +
                    "Download from: https://lite.ip2location.com");
        }

        try {
            // 5. Load the Main Shell (Sidebar + Frame)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/packetvisualiser/fxml/RootLayout.fxml"));
            BorderPane root = loader.load();

            // 6. Initialize the ViewManager
            StackPane contentArea = (StackPane) root.getCenter();
            ViewManager.setContentArea(contentArea);

            // 7. Setup the Window
            Scene scene = new Scene(root, 1150, 750);
            stage.setTitle("NetGuard Pro - Human Packet Visualizer");
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            System.err.println("FATAL UI ERROR: Could not load the main layout.");
            e.printStackTrace();
        }
    }

    // --- HELPER POPUPS FOR LAYMEN ---

    private void showErrorAndExit(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setMinWidth(500);
        alert.getDialogPane().setMaxWidth(500);
        alert.showAndWait();
        System.exit(0);
    }

    private void showWarning(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.getDialogPane().setMinWidth(500);
        alert.getDialogPane().setMaxWidth(500);
        alert.show();
    }

    private boolean showConfirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        return alert.showAndWait().get() == ButtonType.OK;
    }

    public static void main(String[] args) {
        launch();
    }

    public static class Launcher {
        public static void main(String[] args) {
            // This is a "Dummy" starter that tricks Java into loading
            // the FX libraries properly for a single JAR file.
            HelloApplication.main(args);
        }
    }
}