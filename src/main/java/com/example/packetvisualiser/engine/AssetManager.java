package com.example.packetvisualiser.engine;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    // 1. Static final map for efficiency
    private static final Map<String, String> macLookup = new HashMap<>();
    private static final Map<String, String> manualFixes = new HashMap<>();

    // 2. Private constructor: Stops people from doing 'new AssetManager()'
    private AssetManager() {
    }

    static {
        manualFixes.put("echo", "Network Connectivity Test");
        manualFixes.put("discard", "Data Sink (Discard)");
        manualFixes.put("daytime", "Time Server (Daytime)");
        manualFixes.put("qotd", "Quote of the Day Service");
        manualFixes.put("netstat", "Network Status Provider");
        manualFixes.put("systat", "System Status Provider");
        // Look in "data/manuf" inside your resources folder
        try (InputStream inputStream = AssetManager.class.getResourceAsStream("/data/manuf.txt")) {
            if (inputStream == null) {
                throw new RuntimeException("FATAL ERROR: 'manuf.txt' not found in resources folder. The engine cannot start.");
            } else {
                BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;
                while ((line = reader.readLine()) != null) {
                    // 1. Clean the line of invisible spaces at start/end
                    line = line.trim();

                    if (line.startsWith("#") || line.isBlank()) continue;

                    // 2. Split into only TWO parts: [MAC] and [The rest of the line]
                    String[] parts = line.split("\\s+", 3);

                    if (parts.length == 3) {
                        // 3. Clean the key (remove /24, make uppercase, ensure colons)
                        String key = parts[0].split("/")[0].toUpperCase().replace("-", ":");


                        String value = parts[1];

                        macLookup.put(key, value);
                    }
                }

                System.out.println("Successfully loaded " + macLookup.size() + " vendors.");

            }
        } catch (IOException e) {
            // 2. If the file is there but corrupted/unreadable, kill it here too
            throw new RuntimeException("FATAL ERROR: Could not read 'manuf.txt'. Check file permissions.", e);
        }

    }

    // 3. Made STATIC so you can use AssetManager.getVendor() anywhere
    public static String getVendor(String fullMac) {
        if (fullMac == null || fullMac.length() < 8) {
            // Returns the raw input if it's too short to be a MAC
            return "MacAddress is " + fullMac;
        }

        // Standardize everything to UPPSERCASE and Colons
        String cleanMac = fullMac.toUpperCase().replace("-", ":");

        // 1. Check for 14-char specific assignments
        if (cleanMac.length() >= 14) {
            String prefix14 = cleanMac.substring(0, 14);
            if (macLookup.containsKey(prefix14)) return macLookup.get(prefix14);
        }

        // 2. Check for 11-char assignments
        if (cleanMac.length() >= 11) {
            String prefix11 = cleanMac.substring(0, 11);
            if (macLookup.containsKey(prefix11)) return macLookup.get(prefix11);
        }

        // 3. Check standard 8-char prefix
        String prefix8 = cleanMac.substring(0, 8);

        // If not found, return your useful custom message
        return macLookup.getOrDefault(prefix8, "MacAddress is " + cleanMac);
    }
}
