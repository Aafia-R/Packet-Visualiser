package com.example.packetvisualiser.ui;

import com.example.packetvisualiser.engine.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.pcap4j.core.PcapNetworkInterface;
import java.util.List;

public class GatewayController {
    @FXML private ComboBox<String> interfaceSelector;
    @FXML private Label statusLabel;
    private List<PcapNetworkInterface> availableInterfaces;

    @FXML
    public void initialize() {
        // 1. Get the list of real cards from the backend
        availableInterfaces = SessionManager.getAvailableInterfaces();

        for (PcapNetworkInterface nif : availableInterfaces) {
            interfaceSelector.getItems().add(nif.getDescription());
        }
    }

    @FXML
    private void handleStart() {
        String selectedName = interfaceSelector.getValue();
        if (selectedName == null) {
            statusLabel.setText("⚠️ Please select a card first!");
            return;
        }

        // 2. Tell the backend which card we picked
        for (PcapNetworkInterface nif : availableInterfaces) {
            if (nif.getDescription().equals(selectedName)) {
                SessionManager.setActiveInterface(nif);
                break;
            }
        }

        // 3. Ignite the Engines!
        CaptureEngine.getInstance().startCapture();
        PacketProcessor.getInstance().start();

        // 4. Move to the Dashboard
        ViewManager.switchPage("Dashboard.fxml");
    }
}