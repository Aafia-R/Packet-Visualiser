package com.example.packetvisualiser.engine;

import org.pcap4j.packet.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import org.pcap4j.packet.TcpPacket.TcpHeader; // Specific import for headers
import org.pcap4j.packet.UdpPacket.UdpHeader;

public class NetworkEvent {
    // --- Basic Metadata ---
    private final String timestamp;
    private final String protocol;
    private final int packetSize;

    // --- Technical Addresses ---
    private String srcIp = "0.0.0.0";
    private String dstIp = "0.0.0.0";
    private int srcPort = 0;
    private int dstPort = 0;
    private String srcMac = "Unknown";
    private String direction;

    // --- Layman Information ---
    private String deviceName = "Unknown Device";
    private String activity = "System Maintenance";
    private String location = "Unknown";
    private String riskStatus = "✅ Safe";
    private double lat = 0.0;
    private double lon = 0.0;

    // --- Engineer Details ---
    private String tcpFlags = "N/A";
    private byte[] rawData;
    private String hexDump;

    public NetworkEvent(Packet packet, String myLocalIp) {
        // 1. Postmark the packet
        this.timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        this.packetSize = packet.length();

        // 2. Read the "Outer Envelope" (Ethernet / MAC)
        EthernetPacket eth = packet.get(EthernetPacket.class);
        if (eth != null) {
            this.srcMac = eth.getHeader().getSrcAddr().toString();
            // Ask AssetManager who made this hardware
            this.deviceName = AssetManager.getVendor(this.srcMac);
        }

        // 3. Read the "Middle Envelope" (IP Layer)
        IpV4Packet ipV4 = packet.get(IpV4Packet.class);
        if (ipV4 != null) {
            this.srcIp = ipV4.getHeader().getSrcAddr().getHostAddress();
            this.dstIp = ipV4.getHeader().getDstAddr().getHostAddress();
            this.protocol = ipV4.getHeader().getProtocol().name();

            String myIp = SessionManager.getLocalIp();
            // Logic for "Who is talking?"
            if (this.srcIp.equals(myIp)) {
                // SCENARIO: You are sending data out to the internet
                this.deviceName = "This Computer";
                this.direction = "OUTGOING ⬆️";
            }
            else if (this.dstIp.equals(myIp)) {
                // SCENARIO: The internet is sending data to you
                this.direction = "INCOMING ⬇️";
                this.deviceName = AssetManager.getVendor(this.srcMac);
            }
            else {
                // SCENARIO: Two other devices on your Wi-Fi are talking to each other!
                this.direction = "INTERNAL ↔️";
                this.deviceName = AssetManager.getVendor(this.srcMac);
            }

            // LOGIC: Who is the "Other Person"? (The one that isn't YOU)
            String remoteIp = (srcIp.equals(myLocalIp)) ? dstIp : srcIp;

            // Ask Geo Engine where the remote server is
            IPRange locData = GeoCityService.findLocation(remoteIp);
            if (locData != null) {
                this.location = locData.getCity() + ", " + locData.getCountry();
                this.lat = locData.getLatitude();
                this.lon = locData.getLongitude();
            } else {
                this.location = remoteIp;
            }

            // Ask Risk Engine if this IP is a VPN or Proxy
            this.riskStatus = SecurityRiskService.getRiskDescription(remoteIp);
        } else {
            this.protocol = "Non-IPv4";
        }

        // 4. Read the "Inner Envelope" (TCP/UDP Ports)
        if (packet.contains(TcpPacket.class)) {
            TcpPacket tcp = packet.get(TcpPacket.class);
            this.srcPort = tcp.getHeader().getSrcPort().valueAsInt();
            this.dstPort = tcp.getHeader().getDstPort().valueAsInt();


            // Translate the port to a Human Activity
            this.activity = ProtocolDictionary.getService(this.dstPort, "TCP");

            // Extract Flags for the Engineer Mode
            this.tcpFlags = String.format("[%s%s%s]",
                    tcp.getHeader().getSyn() ? "SYN " : "",
                    tcp.getHeader().getAck() ? "ACK " : "",
                    tcp.getHeader().getFin() ? "FIN" : "").trim();

        } else if (packet.contains(UdpPacket.class)) {
            UdpPacket udp = packet.get(UdpPacket.class);
            this.srcPort = udp.getHeader().getSrcPort().valueAsInt();
            this.dstPort = udp.getHeader().getDstPort().valueAsInt();
            this.activity = ProtocolDictionary.getService(this.dstPort, "UDP");
        }

        // 5. Generate the raw Digital DNA for the Engineer
        this.rawData = packet.getRawData();
    }

    /**
     * Builds the "Natural Language" sentence for the Layman Mode.
     */
    public String getHumanStory() {
        StringBuilder sb = new StringBuilder();
        sb.append("Your device ");
        if ("OUTGOING ⬆️".equals(direction)) {
            sb.append("sent data to ");
        } else if ("INCOMING ⬇️".equals(direction)) {
            sb.append("received data from ");
        } else {
            sb.append("exchanged data with ");
        }
        sb.append(location);
        if (deviceName != null && !deviceName.equals("Unknown Device") && !deviceName.equals("This Computer")) {
            sb.append(" (a ").append(deviceName).append(" device)");
        }
        sb.append(". ");
        if (activity != null && !activity.equals("System Maintenance")) {
            sb.append("It was ").append(activity.toLowerCase()).append(" traffic");
        } else {
            sb.append("It was system-level traffic");
        }
        if (packetSize > 0) {
            sb.append(", ").append(packetSize).append(" bytes");
        }
        sb.append(". Security: ").append(riskStatus).append(".");
        return sb.toString();
    }

    /**
     * Safely turns raw bytes into a Hex Dump (16 bytes per line)
     */
    private void generateHexDump() {
        if (rawData == null) {
            hexDump = "";
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < rawData.length; i++) {
            sb.append(String.format("%02X ", rawData[i]));
            if ((i + 1) % 16 == 0) sb.append("\n");
        }
        hexDump = sb.toString();
    }

    public String getTimestamp() { return timestamp; }
    public String getProtocol() { return protocol; }
    public int getPacketSize() { return packetSize; }
    public String getSrcIp() { return srcIp; }
    public String getDstIp() { return dstIp; }
    public int getSrcPort() { return srcPort; }
    public int getDstPort() { return dstPort; }
    public String getSrcMac() { return srcMac; }
    public String getDeviceName() { return deviceName; }
    public String getActivity() { return activity; }
    public String getLocation() { return location; }
    public String getRiskStatus() { return riskStatus; }
    public double getLat() { return lat; }
    public double getLon() { return lon; }
    public String getTcpFlags() { return tcpFlags; }
    public String getHexDump() {
        if (hexDump == null) generateHexDump();
        return hexDump;
    }
    public String getDirection() { return direction; }
}