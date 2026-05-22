package com.example.packetvisualiser.engine;

import org.pcap4j.packet.Packet;
import java.util.function.Consumer;

public class PacketProcessor {
    private static PacketProcessor instance;
    private boolean isRunning = false;

    // This is a "Hook" that allows the UI to receive the finished story
    private Consumer<NetworkEvent> uiCallback;

    private PacketProcessor() {}

    public static PacketProcessor getInstance() {
        if (instance == null) instance = new PacketProcessor();
        return instance;
    }

    /**
     * This method connects the Backend to the UI.
     * The UI will say: "When you finish a story, run this code to show it on screen."
     */
    public void setUiCallback(Consumer<NetworkEvent> callback) {
        this.uiCallback = callback;
    }

    public void start() {
        if (isRunning) return;
        isRunning = true;

        Thread processingThread = new Thread(() -> {
            while (isRunning) {
                try {
                    // 1. Get the next raw packet from the "Waiting Room"
                    Packet rawPacket = PacketBuffer.fetchNextPacket();

                    // 2. SAFETY CHECK: The "No-Vulnerability" Parser
                    // We wrap the analysis in a try-catch so one bad packet
                    // can't crash our whole program.
                    try {
                        // 3. Assemble the Story (This calls City, Risk, MAC, and Port brains)
                        NetworkEvent event = new NetworkEvent(rawPacket, SessionManager.getLocalIp());

                        // 4. Update the Dashboard counters
                        StatsAggregator.processEventForStats(event);

                        // 5. Handle the PAUSE Button logic
                        if (PacketBuffer.isPaused()) {
                            // Save it in the background storage so it's not lost
                            PacketBuffer.saveToPausedStorage(event);
                        } else {
                            // Send it to the UI immediately
                            if (uiCallback != null) {
                                uiCallback.accept(event);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Skipped a malformed packet: " + e.getMessage());
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        processingThread.setName("Analysis-Thread");
        processingThread.setDaemon(true);
        processingThread.start();
    }

    public void stop() {
        isRunning = false;
    }
}