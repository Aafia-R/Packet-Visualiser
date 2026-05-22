package com.example.packetvisualiser.engine;

import org.pcap4j.packet.Packet;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class PacketBuffer {
    // A thread-safe line for raw packets coming from the hardware
    private static final LinkedBlockingQueue<Packet> rawQueue = new LinkedBlockingQueue<>();

    // Storage for events that happened while the user clicked "Pause"
    private static final List<NetworkEvent> pausedStorage = new ArrayList<>();

    private static boolean isPaused = false;

    private PacketBuffer() {}

    // The CaptureEngine calls this thousands of times a second
    public static void addPacket(Packet packet) {
        rawQueue.offer(packet); // Shove it in the line and keep going
    }

    // The PacketProcessor calls this to get the next packet to analyze
    public static Packet fetchNextPacket() throws InterruptedException {
        return rawQueue.take(); // Wait until a packet is available
    }

    public static void setPaused(boolean status) {
        isPaused = status;
    }

    public static boolean isPaused() {
        return isPaused;
    }

    // If paused, we save the event here instead of sending it to the UI
    public static void saveToPausedStorage(NetworkEvent event) {
        synchronized (pausedStorage) {
            pausedStorage.add(event);
        }
    }

    // When "Resume" is clicked, the UI calls this to get everything it missed
    public static List<NetworkEvent> consumePausedStorage() {
        synchronized (pausedStorage) {
            List<NetworkEvent> missedData = new ArrayList<>(pausedStorage);
            pausedStorage.clear();
            return missedData;
        }
    }
}