package com.example.packetvisualiser.engine;

import org.pcap4j.core.PcapAddress;
import org.pcap4j.core.PcapNetworkInterface;
import org.pcap4j.core.Pcaps;
import java.net.Inet4Address;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    private static String localIp = "";
    private static PcapNetworkInterface activeInterface;

    private SessionManager() {}

    /**
     * Returns a list of all cards that are "Real" (not loopback)
     * and have an IP address.
     */
    public static List<PcapNetworkInterface> getAvailableInterfaces() {
        List<PcapNetworkInterface> validCards = new ArrayList<>();
        try {
            List<PcapNetworkInterface> allDevs = Pcaps.findAllDevs();
            for (PcapNetworkInterface nif : allDevs) {
                // Ignore the internal "Loopback" card
                if (nif.isLoopBack()) continue;

                // Only add if the card actually has an IP address
                if (!nif.getAddresses().isEmpty()) {
                    validCards.add(nif);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return validCards;
    }

    /**
     * This is called when the user clicks a card in your UI.
     * It sets the "Identity" of the app.
     */
    public static void setActiveInterface(PcapNetworkInterface nif) {
        activeInterface = nif;
        for (PcapAddress addr : nif.getAddresses()) {
            if (addr.getAddress() instanceof Inet4Address) {
                localIp = addr.getAddress().getHostAddress();
                break;
            }
        }
        System.out.println("App Identity set to: " + localIp);
    }

    public static String getLocalIp() { return localIp; }
    public static PcapNetworkInterface getActiveInterface() { return activeInterface; }

    public static boolean isMe(String ip) {
        return localIp.equals(ip);
    }
}