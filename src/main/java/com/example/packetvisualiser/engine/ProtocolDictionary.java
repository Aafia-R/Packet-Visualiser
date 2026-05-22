package com.example.packetvisualiser.engine;

import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class ProtocolDictionary {
    private static final Map<String, String> portLookup = new HashMap<>();

    // Manual fixes for confusing short names
    private static final Map<String, String> manualFixes = new HashMap<>();

    private ProtocolDictionary() {}

    static {
        // Pre-fill some manual fixes for common confusing codes
        // --- Standard Protocols ---
        manualFixes.put("tcpmux", "Technical Service Manager (tcpmux)");
        manualFixes.put("compressnet", "Data Compression Task (compressnet)");
        manualFixes.put("rje", "Remote Work Dispatcher (rje)");
        manualFixes.put("echo", "Network Connectivity Test (echo)");
        manualFixes.put("discard", "Data Disposal Service (discard)");
        manualFixes.put("systat", "System User Monitor (systat)");
        manualFixes.put("daytime", "Internet Clock Sync (daytime)");
        manualFixes.put("netstat", "Network Status Checker (netstat)");
        manualFixes.put("msp", "Background Messaging Service (msp)");
        manualFixes.put("chargen", "Network Stress Tester (chargen)");
        manualFixes.put("ftp-data", "File Transfer - Data Stream (ftp-data)");
        manualFixes.put("ftp", "File Transfer - Command (ftp)");
        manualFixes.put("ssh", "Secure Remote Control (ssh)");
        manualFixes.put("telnet", "Unsafe Remote Login - Warning! (telnet)");
        manualFixes.put("smtp", "Sending Email (smtp)");
        manualFixes.put("nameserver", "Website Address Resolver (nameserver)");
        manualFixes.put("whois", "Website Ownership Search (whois)");
        manualFixes.put("tacacs", "User Authentication (tacacs)");
        manualFixes.put("domain", "Website Address Lookup - DNS (domain)");
        manualFixes.put("dhcps", "Network Identity Provider - Router (dhcps)");
        manualFixes.put("dhcpc", "Requesting Network Identity (dhcpc)");
        manualFixes.put("tftp", "Basic File Transfer (tftp)");
        manualFixes.put("gopher", "Old-Fashioned Web Browsing (gopher)");
        manualFixes.put("finger", "User Profile Search (finger)");
        manualFixes.put("http", "Unsecured Web Browsing (http)");
        manualFixes.put("kerberos-sec", "Security Login Manager (kerberos-sec)");
        manualFixes.put("pop3", "Receiving Email (pop3)");
        manualFixes.put("rpcbind", "Computer Service Linker (rpcbind)");
        manualFixes.put("ident", "Identity Verification Service (ident)");
        manualFixes.put("ntp", "Automatic Time Synchronization (ntp)");
        manualFixes.put("msrpc", "Windows System Communication (msrpc)");
        manualFixes.put("netbios-ns", "Local Device Discovery (netbios-ns)");
        manualFixes.put("netbios-ssn", "Windows Network Messaging (netbios-ssn)");
        manualFixes.put("imap", "Modern Email Access (imap)");
        manualFixes.put("snmp", "Remote Device Monitoring (snmp)");
        manualFixes.put("bgp", "Internet Route Discovery (bgp)");
        manualFixes.put("irc", "Internet Chat Protocol (irc)");
        manualFixes.put("appleqtc", "Apple QuickTime Video (appleqtc)");
        manualFixes.put("https", "Secure Web Browsing - Encrypted (https)");
        manualFixes.put("microsoft-ds", "Windows File & Printer Sharing (microsoft-ds)");

        // --- Specialized & Gaming Services ---
        manualFixes.put("blackjack", "Windows System Task (blackjack)");
        manualFixes.put("abyss", "Abyss Web Server Data (abyss)");
        manualFixes.put("distinct", "Distinct Network Software (distinct)");
        manualFixes.put("commplex-main", "Home Network Device Hub - UPnP (commplex-main)");
        manualFixes.put("commplex-link", "Home Network Link (commplex-link)");
        manualFixes.put("italk", "Internet Chat / Older System Link (italk)");
        manualFixes.put("doom", "Retro Game Data - Id Software (doom)");
        manualFixes.put("quake", "Action Game Data - Quake (quake)");
        manualFixes.put("minecraft", "Minecraft Game Server (minecraft)");
        manualFixes.put("upnp", "Smart Device Plug-and-Play (upnp)");
        manualFixes.put("mdns", "Apple/Google Device Discovery (mdns)");
        manualFixes.put("zeroconf", "Apple/Google Device Discovery (zeroconf)");
        manualFixes.put("ipp", "Printer Connection (ipp)");
        manualFixes.put("jetdirect", "HP Printer Task (jetdirect)");
        manualFixes.put("backupexec", "Data Backup Task (backupexec)");
        manualFixes.put("lotusnotes", "Business Email - Lotus (lotusnotes)");
        manualFixes.put("ms-sql-s", "Microsoft Database Task (ms-sql-s)");
        manualFixes.put("oracle", "Professional Database Task (oracle)");
        manualFixes.put("radmin-port", "Remote Desktop Control (radmin-port)");
        manualFixes.put("teamviewer", "TeamViewer Remote Support (teamviewer)");
        manualFixes.put("plex", "Plex Media Streaming (plex)");
        manualFixes.put("bittorrent-tracker", "File Sharing - BitTorrent (bittorrent-tracker)");


        try (InputStream is = ProtocolDictionary.class.getResourceAsStream("/data/ports.txt")) {
            if (is == null) {
                throw new RuntimeException("FATAL ERROR: 'ports.txt' not found in resources folder.");
            }

            BufferedReader reader = new BufferedReader(new InputStreamReader(is));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.startsWith("#") || line.isBlank()) continue;

                String[] parts = line.split("\\s+");
                if (parts.length < 2) continue;

                // KEY: The Port/Protocol (e.g., "80/TCP")
                String portKey = parts[1].toUpperCase();

                // VALUE: The Human Description
                String description;
                if (line.contains("#")) {
                    // Take everything after the '#'
                    description = line.split("#", 2)[1].trim();
                } else {
                    // Fallback to the short name, but check our manual fixes first
                    String shortName = parts[0].toLowerCase();
                    description = manualFixes.getOrDefault(shortName, shortName+" service.");
                }

                // IMPORTANT: Don't forget to put it in the map!
                portLookup.put(portKey, description);
            }
        } catch (IOException e) {
            throw new RuntimeException("FATAL ERROR: Could not read 'ports.txt'. Check file permissions.", e);
        }
    }

    // This is the method your CaptureEngine will call
    public static String getService(int port, String protocol) {
        String key = port + "/" + protocol.toUpperCase();

        // 1. Try to find the exact match (e.g., 53/UDP)
        String result = portLookup.get(key);

        if (result != null && !result.equalsIgnoreCase("unknown")) {
            return result;
        }

        // 2. SMART FALLBACK: If not found or name is "unknown", guess based on range
        if (port < 1024) {
            return "System Service (Port " + port + ")";
        } else if (port < 49152) {
            return "Application Data (Port " + port + ")";
        } else {
            return "Temporary Connection";
        }
    }
}
