package com.example.packetvisualiser.engine;

import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.PacketListener;
import org.pcap4j.packet.Packet;

public class CaptureEngine {
    private static CaptureEngine instance;
    private PcapHandle handle;
    private Thread captureThread;

    private CaptureEngine() {}

    public static CaptureEngine getInstance() {
        if (instance == null) instance = new CaptureEngine();
        return instance;
    }

    /**
     * The Ignition Switch. This starts the background thread.
     */
    public void startCapture() {
        PcapNetworkInterface nif = SessionManager.getActiveInterface();

        if (nif == null) {
            System.err.println("No Network Card selected! Use SessionManager first.");
            return;
        }

        captureThread = new Thread(() -> {
            try {
                // 1. Open the "Pipe" to the hardware
                // Parameters: snaplen, mode, timeout
                handle = nif.openLive(65536, PcapNetworkInterface.PromiscuousMode.PROMISCUOUS, 10);

                System.out.println("Sniffer is now listening on: " + nif.getDescription());

                // 2. The Packet Listener (The Callback)
                // This code runs every time a packet is caught
                PacketListener listener = new PacketListener() {
                    @Override
                    public void gotPacket(Packet packet) {
                        // RECALL: We use the PacketBuffer to prevent data loss
                        PacketBuffer.addPacket(packet);
                    }
                };

                // 3. The Infinite Loop
                // -1 means "loop forever until we stop the handle"
                handle.loop(-1, listener);

            } catch (Exception e) {
                System.err.println("Capture Engine Error: " + e.getMessage());
            }
        });

        captureThread.setName("Capture-Thread");
        captureThread.setDaemon(true); // App closes if this is the only thread left
        captureThread.start();
    }

    /**
     * Stops the loop and closes the pipe.
     */
    public void stopCapture() {
        try {
            if (handle != null && handle.isOpen()) {
                handle.breakLoop();
                handle.close();
                System.out.println("Sniffer stopped.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}