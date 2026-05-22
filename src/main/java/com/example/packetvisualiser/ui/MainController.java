package com.example.packetvisualiser.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML private VBox sidebar;
    @FXML private StackPane contentArea;

    // References to the text labels to hide them when collapsed
    @FXML private Label lblBrand, lblGateway, lblDashboard, lblLiveFeed, lblMap, lblDocs;

    private boolean isExpanded = true;

    @FXML
    public void initialize() {
        // Set the area where ViewManager will swap pages
        ViewManager.setContentArea(contentArea);

        // Always start on the Gateway (Select Card) page
        ViewManager.switchPage("Gateway.fxml");
    }

    /**
     * Collapses or expands the sidebar
     */
    @FXML
    private void toggleSidebar() {
        if (isExpanded) {
            // Shrink sidebar to just show icons
            sidebar.setPrefWidth(88);
            setLabelsVisible(false);
            isExpanded = false;
        } else {
            // Expand to show full text
            sidebar.setPrefWidth(320);
            setLabelsVisible(true);
            isExpanded = true;
        }
    }

    private void setLabelsVisible(boolean visible) {
        lblBrand.setVisible(visible);
        lblGateway.setVisible(visible);
        lblDashboard.setVisible(visible);
        lblLiveFeed.setVisible(visible);
        lblMap.setVisible(visible);
        lblDocs.setVisible(visible);

        // 'Managed' false makes the label take up 0 pixels of space when hidden
        lblBrand.setManaged(visible);
        lblGateway.setManaged(visible);
        lblDashboard.setManaged(visible);
        lblLiveFeed.setManaged(visible);
        lblMap.setManaged(visible);
        lblDocs.setManaged(visible);
    }

    @FXML private void showGateway() { ViewManager.switchPage("Gateway.fxml"); }
    @FXML private void showDashboard() { ViewManager.switchPage("Dashboard.fxml"); }
    @FXML private void showLiveFeed() { ViewManager.switchPage("LiveFeed.fxml"); }
    @FXML private void showMap()      { ViewManager.switchPage("MapView.fxml"); }
    @FXML private void showDocs()     { ViewManager.switchPage("Guide.fxml"); }
}
