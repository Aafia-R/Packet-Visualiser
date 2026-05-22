package com.example.packetvisualiser.ui;

import com.example.packetvisualiser.engine.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.util.ArrayList;
import java.util.List;

public class LiveFeedController {

    @FXML private TableView<NetworkEvent> packetTable;
    @FXML private TableColumn<NetworkEvent, String> colTime, colDevice, colActivity, colLocation, colRisk;
    @FXML private TextArea txtHumanStory, txtEngineerInfo, txtHexDump;
    @FXML private Button btnPause;

    // The data containers
    private final ObservableList<NetworkEvent> masterData = FXCollections.observableArrayList();
    private final FilteredList<NetworkEvent> filteredData = new FilteredList<>(masterData);
    private final List<NetworkEvent> pendingEvents = new ArrayList<>();
    private volatile boolean flushScheduled = false;

    @FXML
    public void initialize() {
        // 1. Setup Table Columns (Connects UI to NetworkEvent Getters)
        colTime.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        colDevice.setCellValueFactory(new PropertyValueFactory<>("deviceName"));
        colActivity.setCellValueFactory(new PropertyValueFactory<>("activity"));
        colLocation.setCellValueFactory(new PropertyValueFactory<>("location"));
        colLocation.setCellFactory(col -> new TableCell<NetworkEvent, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    TableRow<NetworkEvent> row = getTableRow();
                    NetworkEvent event = row != null ? row.getItem() : null;
                    if (event != null && !event.getRiskStatus().contains("✅")) {
                        String risk = event.getRiskStatus().toUpperCase();
                        if (risk.contains("VPN") || risk.contains("TOR") || risk.contains("PROXY")) {
                            setStyle("-fx-text-fill: #f0e08a; -fx-background-color: #000000;");
                        } else {
                            setStyle("-fx-text-fill: #ff6b6b; -fx-background-color: #000000;");
                        }
                    } else {
                        setStyle("-fx-text-fill: #52dc93; -fx-background-color: #000000;");
                    }
                }
            }
        });
        colRisk.setCellValueFactory(new PropertyValueFactory<>("riskStatus"));
        colRisk.setCellFactory(col -> new TableCell<NetworkEvent, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    setStyle("-fx-text-fill: #ffffff;");
                }
            }
        });

        packetTable.setItems(filteredData);

        // 2a. Style rows by risk type: privacy=yellow, malicious=red
        packetTable.setRowFactory(tv -> new TableRow<NetworkEvent>() {
            @Override
            protected void updateItem(NetworkEvent event, boolean empty) {
                super.updateItem(event, empty);
                if (event == null || empty || event.getRiskStatus().contains("✅")) {
                    getStyleClass().removeAll("row-privacy", "row-high-risk");
                } else {
                    String risk = event.getRiskStatus().toUpperCase();
                    if (risk.contains("VPN") || risk.contains("TOR") || risk.contains("PROXY")) {
                        getStyleClass().add("row-privacy");
                        getStyleClass().remove("row-high-risk");
                    } else {
                        getStyleClass().add("row-high-risk");
                        getStyleClass().remove("row-privacy");
                    }
                }
            }
        });

        // 2. Listen for clicks on rows
        packetTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) updateDetailsPane(newSelection);
        });

        // 3. Register with the Backend Processor
        PacketProcessor.getInstance().setUiCallback(event -> {
            synchronized (pendingEvents) {
                pendingEvents.add(event);
                if (!flushScheduled) {
                    flushScheduled = true;
                    Platform.runLater(this::flushPending);
                }
            }
        });
    }

    private void flushPending() {
        List<NetworkEvent> batch;
        synchronized (pendingEvents) {
            batch = new ArrayList<>(pendingEvents);
            pendingEvents.clear();
            flushScheduled = false;
        }
        for (int i = batch.size() - 1; i >= 0; i--) {
            masterData.add(0, batch.get(i));
        }
        if (masterData.size() > 1000) {
            masterData.remove(1000, masterData.size());
        }
    }

    /**
     * Logic for the PAUSE Button
     */
    @FXML
    private void handlePause() {
        boolean currentState = PacketBuffer.isPaused();
        PacketBuffer.setPaused(!currentState); // Toggle the backend state

        if (currentState) { // Was paused, now resuming
            btnPause.setText("Pause");
            // CATCH UP: Get all packets that happened while we were paused
            masterData.addAll(0, PacketBuffer.consumePausedStorage());
        } else {
            btnPause.setText("Resume");
        }
    }

    /**
     * Logic for updating the Lower Pane when a row is clicked
     */
    private void updateDetailsPane(NetworkEvent event) {
        txtHumanStory.setText(event.getHumanStory());

        String info = String.format("""
                Protocol: %s
                Size: %d bytes
                Direction: %s
                Source: %s%s
                Destination: %s%s
                MAC: %s
                TCP Flags: %s""",
                event.getProtocol(),
                event.getPacketSize(),
                event.getDirection() != null ? event.getDirection() : "N/A",
                event.getSrcIp(), event.getSrcPort() > 0 ? ":" + event.getSrcPort() : "",
                event.getDstIp(), event.getDstPort() > 0 ? ":" + event.getDstPort() : "",
                event.getSrcMac(),
                event.getTcpFlags()
        );
        txtEngineerInfo.setText(info.stripTrailing());
        txtHexDump.setText(event.getHexDump());
    }

    /**
     * Category Filter Logic (Example: Risk Only)
     */
    // Inside LiveFeedController.java

    /**
     * LOGIC: "Secure" isn't just one port. It's any activity that your
     * ProtocolDictionary labeled as 'Secure' or 'HTTPS'.
     */
    @FXML
    private void filterSecure() {
        filteredData.setPredicate(event -> {
            String act = event.getActivity().toLowerCase();
            // This handles millions of ports because it looks for the TAG 'Secure'
            // provided by your brain classes.
            return act.contains("secure") || act.contains("https") || event.getDstPort() == 443;
        });
    }

    /**
     * LOGIC: "High Risk" filters based on what SecurityRiskService found.
     * If the emoji isn't a green check, it shows up here.
     */
    @FXML
    private void filterRisk() {
        filteredData.setPredicate(event -> {
            // If the risk status is anything other than 'Safe', show it.
            return !event.getRiskStatus().contains("✅");
        });
    }

    /**
     * LOGIC: "Privacy" specifically targets VPNs and TOR nodes.
     */
    @FXML
    private void filterPrivacy() {
        filteredData.setPredicate(event -> {
            String risk = event.getRiskStatus().toUpperCase();
            return risk.contains("VPN") || risk.contains("TOR") || risk.contains("PROXY");
        });
    }

    /**
     * Resets the 'Lens' so the user sees every single packet again.
     */
    @FXML
    private void clearFilters() {
        filteredData.setPredicate(null);
    }
}