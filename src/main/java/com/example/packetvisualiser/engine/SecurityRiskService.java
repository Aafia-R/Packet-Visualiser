package com.example.packetvisualiser.engine;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SecurityRiskService {
    // 1. Storage for the risk ranges
    private static final List<IPRisk> riskDatabase = new ArrayList<>(500000);

    // 2. Cache for instant lookup of repeated IPs
    private static final Map<String, String> riskCache = new HashMap<>();

    private SecurityRiskService() {}

    static {
        System.out.println("Initializing Security Shield... Please wait.");

        // Path to your cleaned risk.csv inside src/main/resources/data/
        try (InputStream is = SecurityRiskService.class.getResourceAsStream("/data/risk.csv")) {
            if (is == null) {
                System.err.println("WARNING: risk.csv not found. Security features will be limited.");
            } else {
                BufferedReader reader = new BufferedReader(new InputStreamReader(is));
                String line;
                while ((line = reader.readLine()) != null) {
                    String[] parts = line.split(",");
                    if (parts.length < 3) continue;

                    try {
                        long start = Long.parseLong(parts[0]);
                        long end = Long.parseLong(parts[1]);
                        String type = parts[2].trim();

                        // Optimization: Only store if it's actually a risk (not "-")
                        if (!type.equals("-")) {
                            riskDatabase.add(new IPRisk(start, end, type));
                        }
                    } catch (NumberFormatException e) {
                        // Skip bad lines
                    }
                }
                // Crucial: Keep it sorted for Binary Search
                Collections.sort(riskDatabase);
                System.out.println("Security Shield Active. Loaded " + riskDatabase.size() + " known risk ranges.");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String getRiskDescription(String ipStr) {
        // 1. Don't scan your own house!
        if (IPUtills.isPrivateIP(ipStr)) {
            return "✅ Local Safe";
        }

        // 2. Check the Cache first
        if (riskCache.containsKey(ipStr)) {
            return riskCache.get(ipStr);
        }

        // 3. Binary Search for the IP
        long targetIpNum = IPUtills.ipToLong(ipStr);
        IPRisk searchKey = new IPRisk(targetIpNum);
        int result = Collections.binarySearch(riskDatabase, searchKey);

        // Calculate index using the range formula
        int index = (result < 0) ? (-(result + 1) - 1) : result;

        if (index >= 0 && index < riskDatabase.size()) {
            IPRisk matched = riskDatabase.get(index);
            if (targetIpNum <= matched.getEndIp()) {
                String riskLabel = translateType(matched.getProxyType());
                riskCache.put(ipStr, riskLabel);
                return riskLabel;
            }
        }

        // 4. Default: No risk found
        return "✅ Direct Connection";
    }

    /**
     * Translates technical codes into "Normal Person" words.
     */
    private static String translateType(String code) {
        switch (code.toUpperCase()) {
            case "VPN": return "🔒 VPN Connection";
            case "TOR": return "🕵️ Anonymous TOR Node";
            case "PUB": return "🌐 Public Proxy";
            case "DCH": return "☁️ Data Center / Hosting";
            case "SES": return "📱 Search Engine Bot";
            default: return "⚠️ Known Proxy (" + code + ")";
        }
    }
}