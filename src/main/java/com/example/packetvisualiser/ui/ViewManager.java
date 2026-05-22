package com.example.packetvisualiser.ui;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class ViewManager {
    private static StackPane contentArea;
    private static final Map<String, Node> pageCache = new HashMap<>();

    public static void setContentArea(StackPane area) {
        contentArea = area;
    }

    public static void switchPage(String fxmlPath) {
        try {
            Node page = pageCache.get(fxmlPath);
            if (page == null) {
                String resourcePath = "/com/example/packetvisualiser/fxml/" + fxmlPath;
                java.net.URL url = ViewManager.class.getResource(resourcePath);
                if (url == null) {
                    System.err.println("Error: Resource not found: " + resourcePath);
                    return;
                }
                FXMLLoader loader = new FXMLLoader(url);
                page = loader.load();
                pageCache.put(fxmlPath, page);
            }
            contentArea.getChildren().setAll(page);
        } catch (IOException e) {
            System.err.println("Error loading " + fxmlPath);
            e.printStackTrace();
        }
    }
}